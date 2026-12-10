use crate::model::{KillResult, ProcessCategory, ProcessInfo};

#[cfg(unix)]
fn send_sigkill_pid(pid: i32) -> Result<(), i32> {
    if pid <= 0 {
        return Err(libc::EINVAL);
    }
    let res = unsafe { libc::kill(pid, libc::SIGKILL) };
    if res == 0 {
        Ok(())
    } else {
        let err = std::io::Error::last_os_error()
            .raw_os_error()
            .unwrap_or(libc::EPERM);
        Err(err)
    }
}

#[cfg(not(unix))]
fn send_sigkill_pid(_pid: i32) -> Result<(), i32> {
    Err(1)
}

#[cfg(target_os = "android")]
fn send_tgkill(pid: i32, tid: i32) -> Result<(), i32> {
    if pid <= 0 || tid <= 0 {
        return Err(libc::EINVAL);
    }
    let res = unsafe { libc::syscall(libc::SYS_tgkill, pid as libc::c_long, tid as libc::c_long, libc::SIGKILL as libc::c_long) };
    if res == 0 {
        Ok(())
    } else {
        let err = std::io::Error::last_os_error()
            .raw_os_error()
            .unwrap_or(libc::EPERM);
        Err(err)
    }
}

#[cfg(not(target_os = "android"))]
fn send_tgkill(pid: i32, _tid: i32) -> Result<(), i32> {
    send_sigkill_pid(pid)
}

pub fn kill_single_process(pid: i32, package_name: &str, self_pid: i32) -> KillResult {
    if pid == self_pid && pid > 0 {
        return KillResult {
            success: false,
            method: "protected".to_string(),
            message: "No se puede cerrar el propio monitor.".to_string(),
            killed_count: 0,
            failed_count: 1,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        };
    }

    if pid > 0 && send_sigkill_pid(pid).is_ok() {
        return KillResult {
            success: true,
            method: "rust_sigkill".to_string(),
            message: format!("Proceso {} cerrado mediante señal Rust SIGKILL.", pid),
            killed_count: 1,
            failed_count: 0,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        };
    }

    let pkg = package_name.trim().to_string();
    if !pkg.is_empty() && !pkg.starts_with('/') {
        KillResult {
            success: false,
            method: "delegate_android".to_string(),
            message: format!("Delegando cierre de {} al sistema Android.", pkg),
            killed_count: 0,
            failed_count: 0,
            needs_android_kill_packages: vec![pkg],
            needs_manual_stop_packages: vec![],
        }
    } else {
        KillResult {
            success: false,
            method: "denied".to_string(),
            message: "El kernel bloqueó el cierre directo (requiere permisos de sistema o root).".to_string(),
            killed_count: 0,
            failed_count: 1,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        }
    }
}

pub fn kill_single_subprocess(
    pid: i32,
    tid: i32,
    package_name: &str,
    self_pid: i32,
) -> KillResult {
    if pid == self_pid && pid > 0 {
        return KillResult {
            success: false,
            method: "protected".to_string(),
            message: "Subproceso del propio monitor protegido.".to_string(),
            killed_count: 0,
            failed_count: 1,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        };
    }

    if pid > 0 && tid > 0 && send_tgkill(pid, tid).is_ok() {
        return KillResult {
            success: true,
            method: "rust_tgkill".to_string(),
            message: format!("Subproceso {} (PID {}) detenido en Rust.", tid, pid),
            killed_count: 1,
            failed_count: 0,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        };
    }

    let pkg = package_name.trim().to_string();
    if !pkg.is_empty() && !pkg.starts_with('/') {
        KillResult {
            success: false,
            method: "delegate_android".to_string(),
            message: format!("El subproceso pertenece a {}; cerrando proceso padre.", pkg),
            killed_count: 0,
            failed_count: 0,
            needs_android_kill_packages: vec![pkg],
            needs_manual_stop_packages: vec![],
        }
    } else {
        KillResult {
            success: false,
            method: "denied".to_string(),
            message: "No se pudo detener el subproceso directamente.".to_string(),
            killed_count: 0,
            failed_count: 1,
            needs_android_kill_packages: vec![],
            needs_manual_stop_packages: vec![],
        }
    }
}

pub fn kill_by_category(
    processes: &[ProcessInfo],
    category: ProcessCategory,
    target_kind: &str,
    self_pid: i32,
) -> KillResult {
    let mut killed_count = 0usize;
    let mut failed_count = 0usize;
    let mut delegate_pkgs: Vec<String> = Vec::new();

    let is_subprocess_mode = target_kind.eq_ignore_ascii_case("subprocesses")
        || target_kind.eq_ignore_ascii_case("subprocesos");

    if is_subprocess_mode {
        for proc_info in processes {
            if proc_info.pid == self_pid {
                continue;
            }
            for sub in &proc_info.subprocesses {
                if sub.category != category || !sub.killable {
                    continue;
                }
                let res = kill_single_subprocess(
                    sub.parent_pid,
                    sub.tid,
                    &sub.parent_package,
                    self_pid,
                );
                killed_count += res.killed_count;
                failed_count += res.failed_count;
                for p in res.needs_android_kill_packages {
                    if !delegate_pkgs.contains(&p) {
                        delegate_pkgs.push(p);
                    }
                }
            }
        }
    } else {
        for proc_info in processes {
            if proc_info.category != category || !proc_info.killable || proc_info.pid == self_pid {
                continue;
            }
            let res = kill_single_process(proc_info.pid, &proc_info.package_name, self_pid);
            killed_count += res.killed_count;
            failed_count += res.failed_count;
            for p in res.needs_android_kill_packages {
                if !delegate_pkgs.contains(&p) {
                    delegate_pkgs.push(p);
                }
            }
        }
    }

    let kind_label = if is_subprocess_mode {
        "subprocesos"
    } else {
        "procesos"
    };

    KillResult {
        success: killed_count > 0 || !delegate_pkgs.is_empty(),
        method: if delegate_pkgs.is_empty() {
            "rust_batch".to_string()
        } else {
            "hybrid_batch".to_string()
        },
        message: format!(
            "Categoría {}: {} {} cerrados directo, {} enviados a cierre Android.",
            category.label_es(),
            killed_count,
            kind_label,
            delegate_pkgs.len()
        ),
        killed_count,
        failed_count,
        needs_android_kill_packages: delegate_pkgs,
        needs_manual_stop_packages: vec![],
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::model::SubprocessInfo;

    #[test]
    fn category_batch_collects_killable_packages() {
        let procs = vec![
            ProcessInfo {
                pid: 1001,
                ppid: 1,
                uid: 10100,
                name: "Rock Player".to_string(),
                package_name: "com.rock.loop".to_string(),
                category: ProcessCategory::AudioMedia,
                memory_kb: 20480,
                cpu_ticks: 100,
                thread_count: 1,
                state: "Ejecutando".to_string(),
                is_audio_active: true,
                audio_reason: Some("Audio activo".to_string()),
                killable: true,
                subprocesses: vec![SubprocessInfo {
                    tid: 1002,
                    parent_pid: 1001,
                    parent_name: "Rock Player".to_string(),
                    parent_package: "com.rock.loop".to_string(),
                    name: "AudioTrack".to_string(),
                    state: "Ejecutando".to_string(),
                    cpu_ticks: 50,
                    category: ProcessCategory::AudioMedia,
                    is_audio_related: true,
                    killable: true,
                    source: "test".to_string(),
                }],
                source: "test".to_string(),
            },
        ];

        let res = kill_by_category(&procs, ProcessCategory::AudioMedia, "subprocesses", 9999);
        assert!(res.success);
        assert_eq!(res.needs_android_kill_packages, vec!["com.rock.loop"]);
    }
}
