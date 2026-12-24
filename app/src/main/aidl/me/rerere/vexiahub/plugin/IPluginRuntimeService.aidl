package me.rerere.vexiahub.plugin;

import me.rerere.vexiahub.plugin.IPluginRuntimeHost;

/** Short-lived WebView invocation service hosted in the :plugin_runtime process. */
interface IPluginRuntimeService {
    String invoke(String requestJson, IPluginRuntimeHost host);
    void cancel(String invocationId);
}
