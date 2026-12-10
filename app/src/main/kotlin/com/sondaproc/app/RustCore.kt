package com.sondaproc.app

object RustCore {
    init {
        System.loadLibrary("proc_guard")
    }

    external fun scanProcesses(hintsJson: String, selfPid: Int): String
    external fun killProcess(pid: Int, packageName: String, selfPid: Int): String
    external fun killSubprocess(pid: Int, tid: Int, packageName: String, selfPid: Int): String
    external fun killCategory(
        processesJson: String,
        categoryKey: String,
        targetKind: String,
        selfPid: Int
    ): String
}
