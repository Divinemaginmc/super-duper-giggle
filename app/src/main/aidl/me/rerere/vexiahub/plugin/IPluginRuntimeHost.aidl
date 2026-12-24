package me.rerere.vexiahub.plugin;

/** Host-side permission gate for one plugin invocation. */
interface IPluginRuntimeHost {
    String handleRpc(String requestJson);
}
