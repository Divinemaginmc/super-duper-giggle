import * as React from "react";
import { useTranslation } from "react-i18next";
import { toast } from "sonner";
import {
  ArrowLeft,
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
import {
  AMBIENT_ACCENTS,
  COLOR_THEMES,
  useTheme,
  type AmbientAccent,
  type ColorTheme,
  type ThemeMode,
} from "~/components/theme-provider";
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

const AMBIENT_SWATCHES: Record<AmbientAccent, string> = {
  cyan: "#00F0FF",
  violet: "#8A2BE2",
  coral: "#FF6B4A",
};

const COLOR_SWATCHES: Record<ColorTheme, string> = {
  default: "linear-gradient(135deg, #000000 0%, #00F0FF 100%)",
  claude: "linear-gradient(135deg, #d9cfc2 0%, #c96442 100%)",
  "t3-chat": "linear-gradient(135deg, #e8d5f2 0%, #8a2be2 100%)",
  mono: "linear-gradient(135deg, #f8f8f8 0%, #27272a 100%)",
  bubblegum: "linear-gradient(135deg, #ffd6ec 0%, #f472b6 100%)",
  custom: "linear-gradient(135deg, #8a2be2 0%, #00f0ff 100%)",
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
    ambient,
    setAmbient,
  } = useTheme();
  const [section, setSection] = React.useState<SettingsSection>("appearance");
  const [customThemeOpen, setCustomThemeOpen] = React.useState(false);

  const currentAssistant = React.useMemo(
    () =>
      assistants.find((assistant) => assistant.id === currentAssistantId) ?? assistants[0] ?? null,
    [assistants, currentAssistantId],
  );

  const assistantName = getAssistantDisplayName(currentAssistant?.name);
  const modelName = getModelDisplayName(currentModel?.displayName, currentModel?.modelId);
  const initials = assistantName
    .split(/\s+/)
    .map((word) => word[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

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
        <DialogContent className="flex h-[min(92vh,46rem)] max-w-4xl flex-col gap-0 overflow-hidden p-0">
          {/* Stitch contextual top bar: back, centered title, trailing balance */}
          <div className="flex shrink-0 items-center justify-between border-b border-outline px-3 py-2">
            <Button
              size="icon"
              variant="ghost"
              aria-label="Close settings"
              onClick={() => onOpenChange(false)}
            >
              <ArrowLeft className="size-5" />
            </Button>
            <DialogHeader className="border-0 p-0 text-center">
              <DialogTitle className="text-[15px] font-medium tracking-[-0.01em]">
                {t("settings.title")}
              </DialogTitle>
              <DialogDescription className="sr-only">
                {t(`settings.${section}_description`)}
              </DialogDescription>
            </DialogHeader>
            <div className="size-9" aria-hidden="true" />
          </div>

          <div className="flex min-h-0 flex-1">
            <nav className="flex w-52 shrink-0 flex-col gap-1 border-r border-outline bg-surface-elevated/60 p-3 max-sm:hidden">
              <div className="mb-4 flex items-center gap-2 px-2 pt-1">
                <Logo className="size-7 rounded-lg" />
                <span className="text-sm font-semibold tracking-tight">Vexia</span>
              </div>
              {SECTIONS.map(({ id, labelKey, icon: Icon }) => {
                const active = section === id;
                return (
                  <button
                    key={id}
                    type="button"
                    data-active={active}
                    onClick={() => setSection(id)}
                    className={cn(
                      "zk-rail flex items-center gap-2 rounded-lg px-3 py-2 text-left text-sm transition-colors duration-state-change",
                      active
                        ? "bg-surface-pill font-medium text-on-surface-pill"
                        : "text-on-surface-muted hover:bg-surface-pill/60 hover:text-on-surface",
                    )}
                  >
                    <Icon className={cn("size-4", active && "text-electric-cyan")} />
                    <span>{t(labelKey)}</span>
                  </button>
                );
              })}
            </nav>

            <div className="flex min-h-0 flex-1 flex-col">
              <div className="min-h-0 flex-1 space-y-6 overflow-y-auto px-4 py-5 sm:px-6">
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

                {/* Identity block (Stitch) */}
                <section className="flex items-center justify-between gap-3 rounded-xl border border-outline bg-surface-elevated p-4">
                  <div className="flex min-w-0 items-center gap-3">
                    <div className="flex size-11 shrink-0 items-center justify-center rounded-full border border-outline bg-surface-pill text-[13px] font-medium text-on-surface-pill">
                      {initials || <Sparkles className="size-4" />}
                    </div>
                    <div className="flex min-w-0 flex-col">
                      <span className="truncate text-[15px] font-medium leading-5 text-on-surface">
                        {assistantName}
                      </span>
                      <span className="truncate text-[13px] leading-[19px] text-on-surface-muted">
                        {modelName || currentProviderName || "Vexia Agent"}
                      </span>
                    </div>
                  </div>
                  <span className="shrink-0 rounded-full border border-outline bg-surface-pill px-2 py-0.5 text-[12px] font-medium text-on-surface-pill">
                    {currentProviderName ? "Active" : "Local"}
                  </span>
                </section>

                {section === "appearance" ? (
                  <>
                    <section className="space-y-2">
                      <h3 className="oled-section-label">{t("settings.theme")}</h3>
                      <div
                        role="radiogroup"
                        aria-label={t("settings.theme")}
                        className="grid grid-cols-3 gap-1 rounded-xl border border-outline bg-surface-elevated p-1"
                      >
                        {THEME_MODES.map((mode) => (
                          <button
                            key={mode}
                            type="button"
                            role="radio"
                            aria-checked={theme === mode}
                            onClick={() => setTheme(mode)}
                            className={cn(
                              "rounded-full px-3 py-1.5 text-sm capitalize transition-colors duration-state-change",
                              theme === mode
                                ? "bg-primary font-medium text-primary-foreground"
                                : "text-on-surface-muted hover:bg-surface-pill hover:text-on-surface",
                            )}
                          >
                            {t(`conversation_sidebar.theme_${mode}`)}
                          </button>
                        ))}
                      </div>
                    </section>

                    <section className="space-y-2">
                      <h3 className="oled-section-label">{t("settings.color_theme")}</h3>
                      <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                        {COLOR_THEMES.map((option) => (
                          <button
                            key={option}
                            type="button"
                            onClick={() => setColorTheme(option)}
                            className={cn(
                              "flex items-center gap-2 rounded-xl border p-2 text-left text-xs transition-colors duration-state-change",
                              colorTheme === option
                                ? "border-outline-strong bg-surface-pill text-on-surface-pill"
                                : "border-outline bg-surface-elevated text-on-surface-muted hover:bg-surface-pill",
                            )}
                          >
                            <span
                              className="size-7 shrink-0 rounded-lg border border-outline"
                              style={{ background: COLOR_SWATCHES[option] }}
                            />
                            <span className="truncate">
                              {t(`conversation_sidebar.color_${option.replace("-", "_")}`)}
                            </span>
                            {colorTheme === option && (
                              <Check className="ml-auto size-3 text-on-surface" />
                            )}
                          </button>
                        ))}
                      </div>
                    </section>

                    {/* Dynamic ambient lighting tokens */}
                    <section className="space-y-2">
                      <h3 className="oled-section-label">Ambient lighting</h3>
                      <div className="flex items-center gap-2 rounded-xl border border-outline bg-surface-elevated p-2">
                        {AMBIENT_ACCENTS.map((accent) => (
                          <button
                            key={accent}
                            type="button"
                            onClick={() => setAmbient(accent)}
                            className={cn(
                              "flex flex-1 items-center justify-center gap-2 rounded-full px-3 py-1.5 text-xs capitalize transition-colors duration-state-change",
                              ambient === accent
                                ? "bg-primary font-medium text-primary-foreground"
                                : "text-on-surface-muted hover:bg-surface-pill hover:text-on-surface",
                            )}
                          >
                            <span
                              className="size-2.5 rounded-full"
                              style={{
                                backgroundColor: AMBIENT_SWATCHES[accent],
                                boxShadow: `0 0 10px ${AMBIENT_SWATCHES[accent]}`,
                              }}
                            />
                            {accent}
                          </button>
                        ))}
                      </div>
                    </section>

                    <section className="space-y-2">
                      <div className="flex items-center justify-between gap-3 rounded-xl border border-outline bg-surface-elevated px-4 py-3">
                        <span className="text-sm text-on-surface">{t("settings.custom_css")}</span>
                        <Button size="sm" variant="secondary" onClick={() => setCustomThemeOpen(true)}>
                          <Sparkles className="size-3.5 text-neon-violet" />
                          {t("conversation_sidebar.edit_custom_css")}
                        </Button>
                      </div>
                    </section>

                    <section className="space-y-2">
                      <h3 className="oled-section-label">
                        {t("conversation_sidebar.language")}
                      </h3>
                      <div className="grid grid-cols-2 gap-2">
                        {LANGUAGES.map((language) => (
                          <button
                            key={language.value}
                            type="button"
                            onClick={() => void i18n.changeLanguage(language.value)}
                            className={cn(
                              "rounded-lg border px-3 py-2 text-left text-sm transition-colors duration-state-change",
                              i18n.resolvedLanguage === language.value
                                ? "border-outline-strong bg-surface-pill text-on-surface-pill"
                                : "border-outline bg-surface-elevated text-on-surface-muted hover:bg-surface-pill",
                            )}
                          >
                            {language.label}
                          </button>
                        ))}
                      </div>
                    </section>

                    <section className="divide-y divide-outline overflow-hidden rounded-xl border border-outline bg-surface-elevated px-4">
                      <label className="flex items-center justify-between gap-3 py-3 text-sm text-on-surface">
                        <span>{t("settings.high_contrast")}</span>
                        <Switch checked={highContrast} onCheckedChange={setHighContrast} />
                      </label>
                      <label className="flex items-center justify-between gap-3 py-3 text-sm text-on-surface">
                        <span>{t("settings.reduce_motion")}</span>
                        <Switch checked={reduceMotion} onCheckedChange={setReduceMotion} />
                      </label>
                    </section>
                  </>
                ) : null}

                {section === "assistants" ? (
                  <div className="space-y-2">
                    <h3 className="oled-section-label">{t("settings.assistants")}</h3>
                    <div className="divide-y divide-outline overflow-hidden rounded-xl border border-outline bg-surface-elevated">
                      {assistants.map((assistant) => {
                        const displayName = getAssistantDisplayName(assistant.name);
                        const selected = assistant.id === currentAssistant?.id;
                        return (
                          <button
                            key={assistant.id}
                            type="button"
                            role="radio"
                            aria-checked={selected}
                            onClick={() => void handleAssistantSelect(assistant.id)}
                            className={cn(
                              "flex w-full items-center justify-between gap-3 p-4 text-left transition-colors duration-state-change",
                              selected
                                ? "bg-surface-pill"
                                : "hover:bg-surface-pill/60",
                            )}
                          >
                            <div className="flex min-w-0 items-center gap-3">
                              <UIAvatar size="sm" name={displayName} avatar={assistant.avatar} />
                              <div className="flex min-w-0 flex-col">
                                <span className="truncate text-[15px] font-medium text-on-surface">
                                  {displayName}
                                </span>
                                <span className="truncate text-[13px] text-on-surface-muted">
                                  {t("settings.assistants_description")}
                                </span>
                              </div>
                            </div>
                            {selected && <Check className="size-5 shrink-0 text-on-surface" />}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                ) : null}

                {section === "providers" ? (
                  <div className="space-y-3">
                    <div className="rounded-xl border border-outline bg-surface-elevated p-4 text-sm">
                      <div className="oled-section-label mb-1">{t("settings.current_assistant")}</div>
                      <div className="font-medium text-on-surface">{assistantName}</div>
                    </div>
                    <div className="rounded-xl border border-outline bg-surface-elevated p-4 text-sm">
                      <div className="oled-section-label mb-1">{t("settings.current_model")}</div>
                      <div className="font-medium text-on-surface">{modelName}</div>
                      {currentProviderName ? (
                        <div className="mt-1 text-xs text-on-surface-muted">
                          {t("settings.provider")}: {currentProviderName}
                        </div>
                      ) : null}
                    </div>
                  </div>
                ) : null}

                {section === "web_access" ? (
                  <div className="space-y-3">
                    <div className="rounded-xl border border-outline bg-surface-elevated p-4 text-sm">
                      <div className="oled-section-label mb-1">{t("settings.web_session")}</div>
                      <div className="text-on-surface">
                        {webAuthEnabled
                          ? t("settings.web_session_locked")
                          : t("settings.web_session_open")}
                      </div>
                    </div>
                    {webAuthEnabled && (
                      <Button variant="destructive" onClick={handleClearSession}>
                        <LogOut className="size-4" />
                        {t("settings.clear_session")}
                      </Button>
                    )}
                  </div>
                ) : null}

                {section === "about" ? (
                  <div className="oled-ambient flex flex-col items-center gap-4 rounded-xl border border-outline bg-surface-elevated px-6 py-10 text-center">
                    <Logo className="size-20 rounded-2xl zk-brand-glow" />
                    <div>
                      <div className="text-xl font-semibold tracking-tight text-on-surface">
                        Vexia
                      </div>
                      <div className="oled-section-label mt-1">
                        {t("settings.brand_caption")}
                      </div>
                    </div>
                    <p className="max-w-sm text-sm text-on-surface-muted">
                      {t("settings.about_description")}
                    </p>
                    <a
                      href="https://vexia-ai.com"
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-xs text-on-surface-muted underline-offset-4 hover:text-electric-cyan hover:underline"
                    >
                      VexiaHub
                    </a>
                  </div>
                ) : null}
              </div>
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
