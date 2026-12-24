import * as React from "react";
import { useTranslation } from "react-i18next";
import { toast } from "sonner";
import {
  Bot,
  Check,
  Cpu,
  Info,
  LogOut,
  Palette,
  ShieldCheck,
  Sparkles,
} from "lucide-react";

import { clearWebAuthToken } from "~/services/api";
import { getAssistantDisplayName, getModelDisplayName } from "~/lib/display";
import { cn } from "~/lib/utils";
import { COLOR_THEMES, useTheme, type ColorTheme, type ThemeMode } from "~/components/theme-provider";
import { CustomThemeDialog } from "~/components/custom-theme-dialog";
import Logo from "~/components/logo";
import { UIAvatar } from "~/components/ui/ui-avatar";
import { Button } from "~/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "~/components/ui/dialog";
import { Switch } from "~/components/ui/switch";
import type { AssistantProfile, ProviderModel } from "~/types";

type SettingsSection = "appearance" | "assistants" | "providers" | "web_access" | "about";

const SECTIONS: Array<{
  id: SettingsSection;
  labelKey: string;
  icon: React.ComponentType<{ className?: string }>;
}> = [
  { id: "appearance", labelKey: "settings.appearance", icon: Palette },
  { id: "assistants", labelKey: "settings.assistants", icon: Bot },
  { id: "providers", labelKey: "settings.providers", icon: Cpu },
  { id: "web_access", labelKey: "settings.web_access", icon: ShieldCheck },
  { id: "about", labelKey: "settings.about", icon: Info },
];

const THEME_MODES: ThemeMode[] = ["dark", "light", "system"];
const LANGUAGES = [
  { value: "zh-CN", label: "Chinese (Simplified)" },
  { value: "en-US", label: "English" },
] as const;

const COLOR_SWATCHES: Record<ColorTheme, string> = {
  default: "linear-gradient(135deg, #04172f 0%, #1eeffe 100%)",
  claude: "linear-gradient(135deg, #d9cfc2 0%, #c96442 100%)",
  "t3-chat": "linear-gradient(135deg, #e8d5f2 0%, #a855f7 100%)",
  mono: "linear-gradient(135deg, #f8f8f8 0%, #555555 100%)",
  bubblegum: "linear-gradient(135deg, #ffd6ec 0%, #f472b6 100%)",
  custom: "linear-gradient(135deg, #8b5cf6 0%, #1eeffe 100%)",
};

export interface SettingsDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  assistants: AssistantProfile[];
  currentAssistantId: string | null;
  onAssistantChange: (assistantId: string) => Promise<void>;
  webAuthEnabled?: boolean;
  currentModel?: ProviderModel | null;
  currentProviderName?: string | null;
}

export function SettingsDialog({
  open,
  onOpenChange,
  assistants,
  currentAssistantId,
  onAssistantChange,
  webAuthEnabled = false,
  currentModel = null,
  currentProviderName = null,
}: SettingsDialogProps) {
  const { t, i18n } = useTranslation();
  const {
    theme,
    setTheme,
    colorTheme,
    setColorTheme,
    customThemeCss,
    setCustomThemeCss,
    highContrast,
    setHighContrast,
    reduceMotion,
    setReduceMotion,
  } = useTheme();
  const [section, setSection] = React.useState<SettingsSection>("appearance");
  const [customThemeOpen, setCustomThemeOpen] = React.useState(false);

  const currentAssistant = React.useMemo(
    () =>
      assistants.find((assistant) => assistant.id === currentAssistantId) ?? assistants[0] ?? null,
    [assistants, currentAssistantId],
  );

  const handleAssistantSelect = async (assistantId: string) => {
    if (assistantId === currentAssistant?.id) return;
    try {
      await onAssistantChange(assistantId);
      const target = assistants.find((assistant) => assistant.id === assistantId);
      toast.success(getAssistantDisplayName(target?.name));
    } catch (error) {
      toast.error(
        error instanceof Error
          ? error.message
          : t("conversation_sidebar.switch_assistant_failed"),
      );
    }
  };

  const handleClearSession = () => {
    clearWebAuthToken();
    toast.success("Web session cleared");
    window.location.reload();
  };

  return (
    <>
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="flex h-[min(88vh,44rem)] max-w-4xl gap-0 overflow-hidden p-0">
          <nav className="flex w-48 shrink-0 flex-col gap-1 border-r bg-sidebar/60 p-3 max-sm:hidden">
            <div className="mb-3 flex items-center gap-2 px-2 pt-1">
              <Logo className="size-7 rounded-lg" />
              <span className="text-sm font-semibold tracking-wide">Zovex Kaze</span>
            </div>
            {SECTIONS.map(({ id, labelKey, icon: Icon }) => {
              const active = section === id;
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => setSection(id)}
                  className={cn(
                    "flex items-center gap-2 rounded-lg px-3 py-2 text-left text-sm transition-colors",
                    active
                      ? "border border-brand-violet/40 bg-brand-violet/15 text-foreground shadow-[0_0_16px_rgb(139_92_246_/_0.15)]"
                      : "text-muted-foreground hover:bg-sidebar-accent hover:text-sidebar-accent-foreground",
                  )}
                >
                  <Icon className={cn("size-4", active && "text-brand-cyan")} />
                  <span>{t(labelKey)}</span>
                </button>
              );
            })}
          </nav>

          <div className="flex min-h-0 flex-1 flex-col">
            <DialogHeader className="border-b px-6 py-4">
              <DialogTitle>{t(`settings.${section}`)}</DialogTitle>
              <DialogDescription>
                {t(`settings.${section}_description`)}
              </DialogDescription>
            </DialogHeader>

            <div className="min-h-0 flex-1 space-y-6 overflow-y-auto px-6 py-5">
              <div className="flex gap-2 overflow-x-auto pb-1 sm:hidden">
                {SECTIONS.map(({ id, labelKey }) => (
                  <Button
                    key={id}
                    size="sm"
                    variant={section === id ? "default" : "secondary"}
                    onClick={() => setSection(id)}
                  >
                    {t(labelKey)}
                  </Button>
                ))}
              </div>

              {section === "appearance" ? (
                <>
                  <section className="space-y-2">
                    <h3 className="zk-section-label">{t("settings.theme")}</h3>
                    <div className="grid grid-cols-3 gap-2 rounded-xl border bg-card/60 p-1">
                      {THEME_MODES.map((mode) => (
                        <button
                          key={mode}
                          type="button"
                          onClick={() => setTheme(mode)}
                          className={cn(
                            "rounded-lg px-3 py-2 text-sm capitalize transition-colors",
                            theme === mode
                              ? "bg-primary text-primary-foreground shadow-[0_0_16px_rgb(30_239_254_/_0.25)]"
                              : "text-muted-foreground hover:bg-muted",
                          )}
                        >
                          {t(`conversation_sidebar.theme_${mode}`)}
                        </button>
                      ))}
                    </div>
                  </section>

                  <section className="space-y-2">
                    <h3 className="zk-section-label">{t("settings.color_theme")}</h3>
                    <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                      {COLOR_THEMES.map((option) => (
                        <button
                          key={option}
                          type="button"
                          onClick={() => setColorTheme(option)}
                          className={cn(
                            "flex items-center gap-2 rounded-xl border p-2 text-left text-xs transition-colors",
                            colorTheme === option
                              ? "border-brand-cyan/70 bg-brand-cyan/10 text-foreground"
                              : "bg-card/50 text-muted-foreground hover:bg-muted/60",
                          )}
                        >
                          <span
                            className="size-7 shrink-0 rounded-lg border border-white/15"
                            style={{ background: COLOR_SWATCHES[option] }}
                          />
                          <span className="truncate">
                            {t(`conversation_sidebar.color_${option.replace("-", "_")}`)}
                          </span>
                          {colorTheme === option && <Check className="ml-auto size-3 text-brand-cyan" />}
                        </button>
                      ))}
                    </div>
                  </section>

                  <section className="space-y-2">
                    <div className="flex items-center justify-between gap-3 rounded-xl border bg-card/50 px-4 py-3">
                      <span className="text-sm">{t("settings.custom_css")}</span>
                      <Button size="sm" variant="secondary" onClick={() => setCustomThemeOpen(true)}>
                        <Sparkles className="size-3.5 text-brand-violet" />
                        {t("conversation_sidebar.edit_custom_css")}
                      </Button>
                    </div>
                  </section>

                  <section className="space-y-2">
                    <h3 className="zk-section-label">{t("conversation_sidebar.language")}</h3>
                    <div className="grid grid-cols-2 gap-2">
                      {LANGUAGES.map((language) => (
                        <button
                          key={language.value}
                          type="button"
                          onClick={() => void i18n.changeLanguage(language.value)}
                          className={cn(
                            "rounded-lg border px-3 py-2 text-left text-sm transition-colors",
                            i18n.resolvedLanguage === language.value
                              ? "border-brand-cyan/60 bg-brand-cyan/10 text-foreground"
                              : "bg-card/50 text-muted-foreground hover:bg-muted/60",
                          )}
                        >
                          {language.label}
                        </button>
                      ))}
                    </div>
                  </section>

                  <section className="divide-y rounded-xl border bg-card/50 px-4">
                    <label className="flex items-center justify-between gap-3 py-3 text-sm">
                      <span>{t("settings.high_contrast")}</span>
                      <Switch checked={highContrast} onCheckedChange={setHighContrast} />
                    </label>
                    <label className="flex items-center justify-between gap-3 py-3 text-sm">
                      <span>{t("settings.reduce_motion")}</span>
                      <Switch checked={reduceMotion} onCheckedChange={setReduceMotion} />
                    </label>
                  </section>
                </>
              ) : null}

              {section === "assistants" ? (
                <div className="space-y-2">
                  {assistants.map((assistant) => {
                    const displayName = getAssistantDisplayName(assistant.name);
                    const selected = assistant.id === currentAssistant?.id;
                    return (
                      <button
                        key={assistant.id}
                        type="button"
                        onClick={() => void handleAssistantSelect(assistant.id)}
                        className={cn(
                          "flex w-full items-center gap-3 rounded-xl border px-3 py-2.5 text-left transition-colors",
                          selected
                            ? "border-brand-cyan/60 bg-brand-cyan/10"
                            : "bg-card/50 hover:bg-muted/60",
                        )}
                      >
                        <UIAvatar size="sm" name={displayName} avatar={assistant.avatar} />
                        <span className="min-w-0 flex-1 truncate text-sm font-medium">{displayName}</span>
                        {selected && (
                          <span className="rounded-full border border-brand-cyan/40 bg-brand-cyan/15 px-2 py-0.5 text-[11px] text-brand-cyan">
                            {t("conversation_sidebar.current")}
                          </span>
                        )}
                      </button>
                    );
                  })}
                </div>
              ) : null}

              {section === "providers" ? (
                <div className="space-y-3">
                  <div className="rounded-xl border bg-card/50 p-4 text-sm">
                    <div className="zk-section-label mb-1">{t("settings.current_assistant")}</div>
                    <div className="font-medium">{getAssistantDisplayName(currentAssistant?.name)}</div>
                  </div>
                  <div className="rounded-xl border bg-card/50 p-4 text-sm">
                    <div className="zk-section-label mb-1">{t("settings.current_model")}</div>
                    <div className="font-medium">
                      {getModelDisplayName(currentModel?.displayName, currentModel?.modelId)}
                    </div>
                    {currentProviderName ? (
                      <div className="mt-1 text-xs text-muted-foreground">
                        {t("settings.provider")}: {currentProviderName}
                      </div>
                    ) : null}
                  </div>
                </div>
              ) : null}

              {section === "web_access" ? (
                <div className="space-y-3">
                  <div className="rounded-xl border bg-card/50 p-4 text-sm">
                    <div className="zk-section-label mb-1">{t("settings.web_session")}</div>
                    <div>
                      {webAuthEnabled
                        ? t("settings.web_session_locked")
                        : t("settings.web_session_open")}
                    </div>
                  </div>
                  {webAuthEnabled && (
                    <Button variant="outline" onClick={handleClearSession}>
                      <LogOut className="size-4" />
                      {t("settings.clear_session")}
                    </Button>
                  )}
                </div>
              ) : null}

              {section === "about" ? (
                <div className="flex flex-col items-center gap-4 rounded-xl border bg-gradient-to-b from-brand-cyan/10 to-card/50 px-6 py-10 text-center">
                  <Logo className="size-20 rounded-2xl zk-brand-glow" />
                  <div>
                    <div className="text-xl font-semibold tracking-wide">Zovex Kaze</div>
                    <div className="zk-section-label mt-1">{t("settings.brand_caption")}</div>
                  </div>
                  <p className="max-w-sm text-sm text-muted-foreground">
                    {t("settings.about_description")}
                  </p>
                  <a
                    href="https://vexia-ai.com"
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-xs text-muted-foreground underline-offset-4 hover:text-brand-cyan hover:underline"
                  >
                    VexiaHub
                  </a>
                </div>
              ) : null}
            </div>
          </div>
        </DialogContent>
      </Dialog>

      <CustomThemeDialog
        open={customThemeOpen}
        initialCss={customThemeCss}
        onOpenChange={setCustomThemeOpen}
        onSave={(css) => {
          setCustomThemeCss(css);
          setColorTheme("custom");
          toast.success(t("conversation_sidebar.custom_theme_saved"));
        }}
      />
    </>
  );
}
