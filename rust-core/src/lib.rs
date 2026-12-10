pub mod killer;
pub mod model;
pub mod scanner;

#[cfg(target_os = "android")]
mod jni_bridge {
    use crate::killer::{kill_by_category, kill_single_process, kill_single_subprocess};
    use crate::model::{AndroidProcessHint, ProcessCategory, ProcessInfo};
    use crate::scanner::scan_all;
    use jni::objects::{JClass, JString};
    use jni::sys::{jint, jstring};
    use jni::JNIEnv;

    fn get_str(env: &mut JNIEnv, s: &JString) -> String {
        env.get_string(s)
            .map(|js| js.to_string_lossy().into_owned())
            .unwrap_or_default()
    }

    fn ret_json(env: &mut JNIEnv, json: String) -> jstring {
        env.new_string(json)
            .map(|s| s.into_raw())
            .unwrap_or(std::ptr::null_mut())
    }

    #[no_mangle]
    pub extern "system" fn Java_com_sondaproc_app_RustCore_scanProcesses(
        mut env: JNIEnv,
        _class: JClass,
        hints_json: JString,
        self_pid: jint,
    ) -> jstring {
        let raw = get_str(&mut env, &hints_json);
        let hints: Vec<AndroidProcessHint> = serde_json::from_str(&raw).unwrap_or_default();
        let summary = scan_all(hints, self_pid);
        let out = serde_json::to_string(&summary).unwrap_or_else(|_| "{}".to_string());
        ret_json(&mut env, out)
    }

    #[no_mangle]
    pub extern "system" fn Java_com_sondaproc_app_RustCore_killProcess(
        mut env: JNIEnv,
        _class: JClass,
        pid: jint,
        package_name: JString,
        self_pid: jint,
    ) -> jstring {
        let pkg = get_str(&mut env, &package_name);
        let result = kill_single_process(pid, &pkg, self_pid);
        let out = serde_json::to_string(&result).unwrap_or_else(|_| "{}".to_string());
        ret_json(&mut env, out)
    }

    #[no_mangle]
    pub extern "system" fn Java_com_sondaproc_app_RustCore_killSubprocess(
        mut env: JNIEnv,
        _class: JClass,
        pid: jint,
        tid: jint,
        package_name: JString,
        self_pid: jint,
    ) -> jstring {
        let pkg = get_str(&mut env, &package_name);
        let result = kill_single_subprocess(pid, tid, &pkg, self_pid);
        let out = serde_json::to_string(&result).unwrap_or_else(|_| "{}".to_string());
        ret_json(&mut env, out)
    }

    #[no_mangle]
    pub extern "system" fn Java_com_sondaproc_app_RustCore_killCategory(
        mut env: JNIEnv,
        _class: JClass,
        processes_json: JString,
        category_key: JString,
        target_kind: JString,
        self_pid: jint,
    ) -> jstring {
        let raw_procs = get_str(&mut env, &processes_json);
        let cat_str = get_str(&mut env, &category_key);
        let kind_str = get_str(&mut env, &target_kind);

        let processes: Vec<ProcessInfo> = serde_json::from_str(&raw_procs).unwrap_or_default();
        let category =
            ProcessCategory::from_str_key(&cat_str).unwrap_or(ProcessCategory::BackgroundApp);

        let result = kill_by_category(&processes, category, &kind_str, self_pid);
        let out = serde_json::to_string(&result).unwrap_or_else(|_| "{}".to_string());
        ret_json(&mut env, out)
    }
}
