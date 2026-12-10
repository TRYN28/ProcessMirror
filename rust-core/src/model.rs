use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum ProcessCategory {
    AudioMedia,
    BackgroundApp,
    ServiceWorker,
    System,
}

impl ProcessCategory {
    pub fn label_es(&self) -> &'static str {
        match self {
            ProcessCategory::AudioMedia => "Audio y Multimedia",
            ProcessCategory::BackgroundApp => "Apps en Segundo Plano",
            ProcessCategory::ServiceWorker => "Servicios y Subprocesos",
            ProcessCategory::System => "Sistema",
        }
    }

    pub fn from_str_key(s: &str) -> Option<Self> {
        match s.trim().to_lowercase().as_str() {
            "audio_media" | "audio" | "multimedia" => Some(ProcessCategory::AudioMedia),
            "background_app" | "apps" | "background" => Some(ProcessCategory::BackgroundApp),
            "service_worker" | "services" | "servicios" => Some(ProcessCategory::ServiceWorker),
            "system" | "sistema" => Some(ProcessCategory::System),
            _ => None,
        }
    }
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct SubprocessInfo {
    pub tid: i32,
    pub parent_pid: i32,
    pub parent_name: String,
    pub parent_package: String,
    pub name: String,
    pub state: String,
    pub cpu_ticks: u64,
    pub category: ProcessCategory,
    pub is_audio_related: bool,
    pub killable: bool,
    pub source: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ProcessInfo {
    pub pid: i32,
    pub ppid: i32,
    pub uid: u32,
    pub name: String,
    pub package_name: String,
    pub category: ProcessCategory,
    pub memory_kb: u64,
    pub cpu_ticks: u64,
    pub thread_count: usize,
    pub state: String,
    pub is_audio_active: bool,
    pub audio_reason: Option<String>,
    pub killable: bool,
    pub subprocesses: Vec<SubprocessInfo>,
    pub source: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ScanSummary {
    pub total_processes: usize,
    pub total_subprocesses: usize,
    pub audio_suspects: usize,
    pub total_memory_kb: u64,
    pub proc_readable_count: usize,
    pub processes: Vec<ProcessInfo>,
}

#[derive(Debug, Clone, Deserialize)]
pub struct AndroidProcessHint {
    pub pid: i32,
    pub package_name: String,
    pub app_label: String,
    pub importance: String,
    pub is_audio_active: bool,
    pub audio_detail: Option<String>,
    pub is_system_app: bool,
    pub memory_kb: u64,
    pub source: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct KillResult {
    pub success: bool,
    pub method: String,
    pub message: String,
    pub killed_count: usize,
    pub failed_count: usize,
    pub needs_android_kill_packages: Vec<String>,
    pub needs_manual_stop_packages: Vec<String>,
}
