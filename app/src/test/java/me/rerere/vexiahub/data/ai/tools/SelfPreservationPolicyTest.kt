package me.rerere.vexiahub.data.ai.tools

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SelfPreservationPolicyTest {
    private val policy = SelfPreservationPolicy(
        applicationId = "me.rerere.vexiahub.test",
        appDataRoots = setOf("/data/user/0/me.rerere.vexiahub.test"),
    )

    @Test
    fun `package manager mutations cannot target the protected app`() {
        listOf(
            "pm uninstall me.rerere.vexiahub.test",
            "pm disable-user --user 0 me.rerere.vexiahub.test",
            "pm suspend me.rerere.vexiahub.test",
            "am force-stop me.rerere.vexiahub.test",
            "pm clear me.rerere.vexiahub.test",
            "pm revoke me.rerere.vexiahub.test android.permission.CAMERA",
            "pm hide me.rerere.vexiahub.test",
            "appops set me.rerere.vexiahub.test CAMERA deny",
        ).forEach { command ->
            assertNotNull(policy.checkShellCommand(command))
        }

        assertNull(policy.checkShellCommand("pm clear com.example.other"))
        assertNull(policy.checkShellCommand("pm clear me.rerere.vexiahub.test.helper"))
        assertNull(policy.checkShellCommand("pm clear com.example.me.rerere.vexiahub.test"))
        assertNull(policy.checkShellCommand("pm enable me.rerere.vexiahub.test"))
        assertNull(policy.checkShellCommand("appops get me.rerere.vexiahub.test"))
    }

    @Test
    fun `structured mutation seams protect only the app and its core data`() {
        assertNotNull(policy.checkPackageMutation("ME.RERERE.VEXIAHUB.TEST"))
        assertNull(policy.checkPackageMutation("com.example.other"))

        assertNotNull(
            policy.checkAppPrivateMutation(
                "/data/user/0/me.rerere.vexiahub.test/databases/vexiahub.db",
            ),
        )
        assertNotNull(
            policy.checkAppPrivateMutation(
                "/data/user/0/me.rerere.vexiahub.test/datastore/settings.preferences_pb",
            ),
        )
        assertNull(
            policy.checkAppPrivateMutation(
                "/data/user/0/me.rerere.vexiahub.test/files/exports/report.md",
            ),
        )
    }

    @Test
    fun `cmd package aliases cannot bypass self preservation`() {
        assertNotNull(policy.checkShellCommand("cmd package uninstall me.rerere.vexiahub.test"))
        assertNotNull(policy.checkShellCommand("cmd package clear me.rerere.vexiahub.test"))
        assertNotNull(
            policy.checkShellCommand(
                "cmd package set-component-enabled-setting " +
                    "me.rerere.vexiahub.test/.assistant.SystemAssistantOverlayEntryActivity disabled",
            ),
        )
        assertNotNull(policy.checkShellCommand("cmd activity force-stop me.rerere.vexiahub.test"))
    }

    @Test
    fun `core app data cannot be mutated through shell commands`() {
        listOf(
            "rm -rf /data/user/0/me.rerere.vexiahub.test/databases",
            "truncate -s 0 /data/user/0/me.rerere.vexiahub.test/datastore/settings.preferences_pb",
            "mv /data/user/0/me.rerere.vexiahub.test/shared_prefs/settings.xml /tmp/settings.xml",
            "sqlite3 /data/user/0/me.rerere.vexiahub.test/databases/vexiahub.db 'drop table messages'",
            "echo broken > /data/user/0/me.rerere.vexiahub.test/files/datastore/settings.pb",
            "rm /data/user/0/me.rerere.vexiahub.test/files/../databases/vexiahub.db",
            "/system/bin/rm -rf /data/user/0/me.rerere.vexiahub.test/databases",
        ).forEach { command ->
            assertNotNull(policy.checkShellCommand(command))
        }

        assertNull(
            policy.checkShellCommand(
                "sqlite3 /data/user/0/me.rerere.vexiahub.test/databases/vexiahub.db 'select count(*) from messages'",
            ),
        )
        assertNull(policy.checkShellCommand("rm -rf /workspace/build/tmp"))
        assertNull(
            policy.checkShellCommand(
                "cat /data/user/0/me.rerere.vexiahub.test/databases/vexiahub.db; echo ok > /data/local/tmp/result",
            ),
        )
    }
}
