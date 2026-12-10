use crate::model::{
    AndroidProcessHint, ProcessCategory, ProcessInfo, ScanSummary, SubprocessInfo,
};
use std::collections::HashMap;
use std::fs;
use std::path::Path;

const AUDIO_KEYWORDS: &[&str] = &[
    "audio",
    "media",
    "player",
    "exoplayer",
    "music",
    "musica",
    "sound",
    "sonido",
    "track",
    "audiotrack",
    "mediacodec",
    "playback",
    "mixer",
    "soundpool",
    "spotify",
    "youtube",
    "vlc",
    "radio",
    "podcast",
    "ringtone",
    "ffmpeg",
    "ogg",
    "mp3",
    "aac",
    "flac",
    "opus",
    "stream",
    "decoder",
    "audioserver",
    "mediaserver",
];

const SYSTEM_PREFIXES: &[&str] = &[
    "/system/",
    "/vendor/",
    "/apex/",
    "system_server",
    "zygote",
    "surfaceflinger",
    "servicemanager",
    "hwservicemanager",
    "vold",
    "netd",
    "init",
    "kthreadd",
    "ueventd",
    "logd",
    "lmkd",
    "com.android.systemui",
    "com.android.phone",
    "com.android.settings",
];

#[derive(Debug, Default)]
pub struct ParsedStat {
    pub comm: String,
    pub state: String,
    pub ppid: i32,
    pub cpu_ticks: u64,
}

#[derive(Debug, Default)]
pub struct ParsedStatus {
    pub uid: u32,
    pub ppid: i32,
    pub threads: usize,
    pub vm_rss_kb: u64,
}

pub fn translate_state(code: &str) -> String {
    match code {
        "R" => "Ejecutando".to_string(),
        "S" => "En espera".to_string(),
        "D" => "E/S bloqueada".to_string(),
        "Z" => "Zombi".to_string(),
        "T" | "t" => "Detenido".to_string(),
        "I" => "Inactivo".to_string(),
        other => other.to_string(),
    }
}

pub fn parse_proc_stat(content: &str) -> Option<ParsedStat> {
    let open_paren = content.find('(')?;
    let close_paren = content.rfind(')')?;
    if close_paren <= open_paren {
        return None;
    }
    let comm = content[open_paren + 1..close_paren].to_string();
    let rest = content[close_paren + 1..].trim();
    let fields: Vec<&str> = rest.split_whitespace().collect();
    if fields.len() < 13 {
        return None;
    }
    let state = translate_state(fields[0]);
    let ppid = fields[1].parse::<i32>().unwrap_or(0);
    let utime = fields[11].parse::<u64>().unwrap_or(0);
    let stime = fields[12].parse::<u64>().unwrap_or(0);
    Some(ParsedStat {
        comm,
        state,
        ppid,
        cpu_ticks: utime.saturating_add(stime),
    })
}

pub fn parse_proc_status(content: &str) -> ParsedStatus {
    let mut status = ParsedStatus::default();
    for line in content.lines() {
        if let Some(val) = line.strip_prefix("Uid:") {
            if let Some(first) = val.split_whitespace().next() {
                status.uid = first.parse::<u32>().unwrap_or(0);
            }
        } else if let Some(val) = line.strip_prefix("PPid:") {
            status.ppid = val.trim().parse::<i32>().unwrap_or(0);
        } else if let Some(val) = line.strip_prefix("Threads:") {
            status.threads = val.trim().parse::<usize>().unwrap_or(1);
        } else if let Some(val) = line.strip_prefix("VmRSS:") {
            if let Some(num) = val.split_whitespace().next() {
                status.vm_rss_kb = num.parse::<u64>().unwrap_or(0);
            }
        }
    }
    status
}

pub fn matches_audio_keyword(text: &str) -> Option<&'static str> {
    let lower = text.to_lowercase();
    AUDIO_KEYWORDS
        .iter()
        .copied()
        .find(|kw| lower.contains(kw))
}

pub fn is_system_name(name: &str, package_name: &str, uid: u32, is_system_app: bool) -> bool {
    if is_system_app {
        return true;
    }
    if uid > 0 && uid < 10000 {
        return true;
    }
    let lower_name = name.to_lowercase();
    let lower_pkg = package_name.to_lowercase();
    SYSTEM_PREFIXES
        .iter()
        .any(|p| lower_name.starts_with(p) || lower_pkg.starts_with(p))
}

pub fn classify_process(
    name: &str,
    package_name: &str,
    uid: u32,
    is_audio_active: bool,
    is_system_app: bool,
    importance: &str,
    subprocesses: &[SubprocessInfo],
) -> (ProcessCategory, Option<String>) {
    if is_audio_active {
        return (
            ProcessCategory::AudioMedia,
            Some("Sesión de audio o reproducción activa detectada".to_string()),
        );
    }
    if let Some(kw) = matches_audio_keyword(name).or_else(|| matches_audio_keyword(package_name)) {
        return (
            ProcessCategory::AudioMedia,
            Some(format!("Coincidencia de audio/media ({})", kw)),
        );
    }
    if let Some(sub) = subprocesses.iter().find(|s| s.is_audio_related) {
        return (
            ProcessCategory::AudioMedia,
            Some(format!("Subproceso de audio activo: {}", sub.name)),
        );
    }
    if is_system_name(name, package_name, uid, is_system_app) {
        return (ProcessCategory::System, None);
    }
    if importance.eq_ignore_ascii_case("service")
        || name.contains(':')
        || package_name.contains(':')
    {
        return (ProcessCategory::ServiceWorker, None);
    }
    (ProcessCategory::BackgroundApp, None)
}

fn read_cmdline(proc_dir: &Path) -> Option<String> {
    let bytes = fs::read(proc_dir.join("cmdline")).ok()?;
    if bytes.is_empty() {
        return None;
    }
    let text = bytes
        .split(|&b| b == 0)
        .filter(|s| !s.is_empty())
        .map(|s| String::from_utf8_lossy(s).into_owned())
        .collect::<Vec<_>>()
        .join(" ");
    let trimmed = text.trim().to_string();
    if trimmed.is_empty() {
        None
    } else {
        Some(trimmed)
    }
}

fn scan_subprocesses_for_pid(
    pid: i32,
    parent_name: &str,
    parent_package: &str,
    parent_category: ProcessCategory,
    parent_killable: bool,
) -> Vec<SubprocessInfo> {
    let task_dir = Path::new("/proc").join(pid.to_string()).join("task");
    let entries = match fs::read_dir(&task_dir) {
        Ok(e) => e,
        Err(_) => return Vec::new(),
    };

    let mut subs = Vec::new();
    for entry in entries.flatten() {
        let tid_str = entry.file_name().to_string_lossy().into_owned();
        let Ok(tid) = tid_str.parse::<i32>() else {
            continue;
        };
        let stat_content = fs::read_to_string(entry.path().join("stat")).unwrap_or_default();
        let comm_content = fs::read_to_string(entry.path().join("comm"))
            .unwrap_or_default()
            .trim()
            .to_string();
        let parsed = parse_proc_stat(&stat_content).unwrap_or_default();
        let thread_name = if !comm_content.is_empty() {
            comm_content
        } else if !parsed.comm.is_empty() {
            parsed.comm
        } else {
            format!("thread-{}", tid)
        };

        let is_audio = matches_audio_keyword(&thread_name).is_some()
            || parent_category == ProcessCategory::AudioMedia;
        let sub_cat = if is_audio {
            ProcessCategory::AudioMedia
        } else if parent_category == ProcessCategory::System {
            ProcessCategory::System
        } else {
            ProcessCategory::ServiceWorker
        };

        subs.push(SubprocessInfo {
            tid,
            parent_pid: pid,
            parent_name: parent_name.to_string(),
            parent_package: parent_package.to_string(),
            name: thread_name,
            state: if parsed.state.is_empty() {
                "En espera".to_string()
            } else {
                parsed.state
            },
            cpu_ticks: parsed.cpu_ticks,
            category: sub_cat,
            is_audio_related: is_audio,
            killable: parent_killable && tid != pid,
            source: "/proc/task".to_string(),
        });
    }
    subs
}

pub fn scan_all(android_hints: Vec<AndroidProcessHint>, self_pid: i32) -> ScanSummary {
    let mut hint_by_pid: HashMap<i32, AndroidProcessHint> = HashMap::new();
    let mut hint_by_pkg: HashMap<String, AndroidProcessHint> = HashMap::new();
    for h in android_hints {
        if h.pid > 0 {
            hint_by_pid.insert(h.pid, h.clone());
        }
        if !h.package_name.is_empty() {
            hint_by_pkg
                .entry(h.package_name.clone())
                .and_modify(|existing| {
                    if h.is_audio_active {
                        existing.is_audio_active = true;
                        existing.audio_detail = h.audio_detail.clone().or(existing.audio_detail.clone());
                    }
                    if existing.pid <= 0 && h.pid > 0 {
                        existing.pid = h.pid;
                    }
                })
                .or_insert(h);
        }
    }

    let mut processes_map: HashMap<String, ProcessInfo> = HashMap::new();
    let mut proc_readable_count: usize = 0;

    if let Ok(entries) = fs::read_dir("/proc") {
        for entry in entries.flatten() {
            let name_os = entry.file_name();
            let pid_str = name_os.to_string_lossy();
            let Ok(pid) = pid_str.parse::<i32>() else {
                continue;
            };
            if pid <= 0 {
                continue;
            }
            let proc_path = entry.path();
            let stat_content = match fs::read_to_string(proc_path.join("stat")) {
                Ok(s) => s,
                Err(_) => continue,
            };
            proc_readable_count += 1;
            let parsed_stat = parse_proc_stat(&stat_content).unwrap_or_default();
            let status_content = fs::read_to_string(proc_path.join("status")).unwrap_or_default();
            let parsed_status = parse_proc_status(&status_content);
            let cmdline = read_cmdline(&proc_path).unwrap_or_else(|| parsed_stat.comm.clone());

            let hint = hint_by_pid
                .get(&pid)
                .or_else(|| hint_by_pkg.get(&cmdline))
                .cloned();

            let package_name = hint
                .as_ref()
                .map(|h| h.package_name.clone())
                .filter(|p| !p.is_empty())
                .unwrap_or_else(|| cmdline.split_whitespace().next().unwrap_or(&cmdline).to_string());

            let display_name = hint
                .as_ref()
                .map(|h| h.app_label.clone())
                .filter(|l| !l.is_empty())
                .unwrap_or_else(|| {
                    if !parsed_stat.comm.is_empty() {
                        parsed_stat.comm.clone()
                    } else {
                        package_name.clone()
                    }
                });

            let is_audio_hint = hint.as_ref().map(|h| h.is_audio_active).unwrap_or(false);
            let is_system_app = hint.as_ref().map(|h| h.is_system_app).unwrap_or(false);
            let importance = hint
                .as_ref()
                .map(|h| h.importance.as_str())
                .unwrap_or("background");

            let killable = pid != self_pid && !is_system_name(&display_name, &package_name, parsed_status.uid, is_system_app);

            let (prelim_cat, _) = classify_process(
                &display_name,
                &package_name,
                parsed_status.uid,
                is_audio_hint,
                is_system_app,
                importance,
                &[],
            );

            let subprocesses = scan_subprocesses_for_pid(
                pid,
                &display_name,
                &package_name,
                prelim_cat,
                killable,
            );

            let (category, mut audio_reason) = classify_process(
                &display_name,
                &package_name,
                parsed_status.uid,
                is_audio_hint,
                is_system_app,
                importance,
                &subprocesses,
            );

            if let Some(detail) = hint.as_ref().and_then(|h| h.audio_detail.clone()) {
                audio_reason = Some(detail);
            }

            let memory_kb = if parsed_status.vm_rss_kb > 0 {
                parsed_status.vm_rss_kb
            } else {
                hint.as_ref().map(|h| h.memory_kb).unwrap_or(0)
            };

            let key = format!("pid:{}:{}", pid, package_name);
            processes_map.insert(
                key,
                ProcessInfo {
                    pid,
                    ppid: if parsed_status.ppid > 0 {
                        parsed_status.ppid
                    } else {
                        parsed_stat.ppid
                    },
                    uid: parsed_status.uid,
                    name: display_name,
                    package_name,
                    category,
                    memory_kb,
                    cpu_ticks: parsed_stat.cpu_ticks,
                    thread_count: subprocesses.len().max(parsed_status.threads),
                    state: if parsed_stat.state.is_empty() {
                        "En espera".to_string()
                    } else {
                        parsed_stat.state
                    },
                    is_audio_active: category == ProcessCategory::AudioMedia,
                    audio_reason,
                    killable,
                    subprocesses,
                    source: if hint.is_some() {
                        "Rust /proc + Android".to_string()
                    } else {
                        "Rust /proc".to_string()
                    },
                },
            );
        }
    }

    // Merge Android-discovered apps/sessions not directly visible in /proc (e.g. hidepid=2)
    let existing_pkgs: std::collections::HashSet<String> = processes_map
        .values()
        .map(|p| p.package_name.clone())
        .collect();

    for (pkg, hint) in hint_by_pkg {
        if existing_pkgs.contains(&pkg) {
            continue;
        }
        let killable = hint.pid != self_pid && !hint.is_system_app;
        let (category, mut audio_reason) = classify_process(
            &hint.app_label,
            &hint.package_name,
            10000,
            hint.is_audio_active,
            hint.is_system_app,
            &hint.importance,
            &[],
        );
        if let Some(detail) = hint.audio_detail.clone() {
            audio_reason = Some(detail);
        }
        let synth_tid = if hint.pid > 0 { hint.pid } else { -1 };
        let sub = SubprocessInfo {
            tid: synth_tid,
            parent_pid: hint.pid,
            parent_name: hint.app_label.clone(),
            parent_package: hint.package_name.clone(),
            name: if hint.is_audio_active {
                "MediaPlaybackWorker".to_string()
            } else {
                format!("{} ({})", hint.importance, hint.source)
            },
            state: if hint.is_audio_active {
                "Ejecutando".to_string()
            } else {
                "En espera".to_string()
            },
            cpu_ticks: 0,
            category: if hint.is_audio_active {
                ProcessCategory::AudioMedia
            } else if hint.is_system_app {
                ProcessCategory::System
            } else {
                ProcessCategory::ServiceWorker
            },
            is_audio_related: hint.is_audio_active,
            killable,
            source: hint.source.clone(),
        };

        let key = format!("pkg:{}", pkg);
        processes_map.insert(
            key,
            ProcessInfo {
                pid: hint.pid,
                ppid: 1,
                uid: if hint.is_system_app { 1000 } else { 10000 },
                name: if hint.app_label.is_empty() {
                    pkg.clone()
                } else {
                    hint.app_label
                },
                package_name: pkg,
                category,
                memory_kb: hint.memory_kb,
                cpu_ticks: 0,
                thread_count: 1,
                state: if hint.is_audio_active {
                    "Ejecutando".to_string()
                } else {
                    "En segundo plano".to_string()
                },
                is_audio_active: category == ProcessCategory::AudioMedia,
                audio_reason,
                killable,
                subprocesses: vec![sub],
                source: hint.source,
            },
        );
    }

    let mut processes: Vec<ProcessInfo> = processes_map.into_values().collect();
    // Sort: Audio suspects first, then killable background apps, then services, then system
    processes.sort_by(|a, b| {
        let rank = |c: ProcessCategory| match c {
            ProcessCategory::AudioMedia => 0,
            ProcessCategory::BackgroundApp => 1,
            ProcessCategory::ServiceWorker => 2,
            ProcessCategory::System => 3,
        };
        rank(a.category)
            .cmp(&rank(b.category))
            .then_with(|| b.memory_kb.cmp(&a.memory_kb))
            .then_with(|| a.name.to_lowercase().cmp(&b.name.to_lowercase()))
    });

    let total_processes = processes.len();
    let total_subprocesses = processes.iter().map(|p| p.subprocesses.len()).sum();
    let audio_suspects = processes
        .iter()
        .filter(|p| p.category == ProcessCategory::AudioMedia)
        .count();
    let total_memory_kb = processes.iter().map(|p| p.memory_kb).sum();

    ScanSummary {
        total_processes,
        total_subprocesses,
        audio_suspects,
        total_memory_kb,
        proc_readable_count,
        processes,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn parses_proc_stat_with_spaces_in_comm() {
        let line = "1234 (Audio Track Mixer) S 100 100 100 0 -1 4194304 10 0 0 0 45 15 0 0 20 0 4 0 100 1024 50";
        let parsed = parse_proc_stat(line).expect("should parse stat");
        assert_eq!(parsed.comm, "Audio Track Mixer");
        assert_eq!(parsed.state, "En espera");
        assert_eq!(parsed.ppid, 100);
        assert_eq!(parsed.cpu_ticks, 60);
    }

    #[test]
    fn parses_proc_status_fields() {
        let content = "Name:\tcom.example.rock\nUid:\t10234\t10234\t10234\t10234\nPPid:\t512\nThreads:\t14\nVmRSS:\t48200 kB\n";
        let st = parse_proc_status(content);
        assert_eq!(st.uid, 10234);
        assert_eq!(st.ppid, 512);
        assert_eq!(st.threads, 14);
        assert_eq!(st.vm_rss_kb, 48200);
    }

    #[test]
    fn detects_audio_loop_suspects_from_hints_and_names() {
        let hints = vec![
            AndroidProcessHint {
                pid: 4412,
                package_name: "com.hidden.musicloop".to_string(),
                app_label: "Hidden Player".to_string(),
                importance: "service".to_string(),
                is_audio_active: true,
                audio_detail: Some("Reproduciendo audio en segundo plano".to_string()),
                is_system_app: false,
                memory_kb: 32000,
                source: "AudioManager".to_string(),
            },
            AndroidProcessHint {
                pid: 5500,
                package_name: "com.example.notes".to_string(),
                app_label: "Notas".to_string(),
                importance: "cached".to_string(),
                is_audio_active: false,
                audio_detail: None,
                is_system_app: false,
                memory_kb: 12000,
                source: "UsageStats".to_string(),
            },
        ];

        let summary = scan_all(hints, 9999);
        assert!(summary.audio_suspects >= 1);
        let first = &summary.processes[0];
        assert_eq!(first.category, ProcessCategory::AudioMedia);
        assert!(first.is_audio_active);
    }
}
