#!/usr/bin/env python3
"""Android Locale Manager TUI Application."""

import sys
import asyncio
from pathlib import Path

# Add src to path for imports
sys.path.insert(0, str(Path(__file__).parent))

import click
from config import Config
from app import LocaleTuiApp
from services.xml_parser import StringsXmlParser
from services.translator import AITranslator
from models.entry import TranslationEntry


def load_config() -> Config:
    """Load configuration from file."""
    config_path = Path(__file__).parent.parent / "config.yml"

    if not config_path.exists():
        click.echo(f"Error: Configuration file not found: {config_path}", err=True)
        click.echo("Create config.yml from the template file.", err=True)
        sys.exit(1)

    try:
        config = Config.load(config_path)
    except Exception as e:
        click.echo(f"Error: Failed to load configuration - {e}", err=True)
        sys.exit(1)

    # Validate configuration
    if not config.openai_api_key:
        click.echo("Warning: OPENAI_API_KEY is not set. AI translation will be unavailable.", err=True)

    return config


@click.group(invoke_without_command=True)
@click.pass_context
def cli(ctx):
    """Android Locale Manager - manage and translate Android string resources

    Launch the TUI with no arguments, or use subcommands for CLI operations.
    """
    if ctx.invoked_subcommand is None:
        # No command provided, launch TUI
        config = load_config()
        app = LocaleTuiApp(config)
        app.run()


@cli.command("test-connection")
def test_connection():
    """Test the AI service connection

    \b
    Example:
        locale-tui test-connection
    """
    config = load_config()

    if not config.openai_api_key:
        click.echo("Error: OPENAI_API_KEY is not set; cannot test the connection.", err=True)
        sys.exit(1)

    click.echo("AI service configuration:")
    click.echo(f"  Base URL: {config.openai_base_url}")
    click.echo(f"  Model: {config.translation_model}")
    click.echo("Testing connection...")

    async def test_async():
        translator = AITranslator(config)
        return await translator.test_connection()

    try:
        content = asyncio.run(test_async())
        click.echo("✓ Connection succeeded")
        if content:
            click.echo(f"Response: {content}")
        else:
            click.echo("Response was empty, but the API returned a valid result.")
    except Exception as e:
        click.echo(f"✗ Connection failed: {e}", err=True)
        sys.exit(1)


@cli.command()
@click.argument("key")
@click.argument("value")
@click.option(
    "--module",
    "-m",
    default=None,
    help="Module name (defaults to the first module in config)",
)
@click.option("--skip-translate", is_flag=True, help="Skip automatic translation and add only the source language entry")
def add(key: str, value: str, module: str, skip_translate: bool):
    """Add a new locale entry and translate it automatically

    \b
    Examples:
        locale-tui add hello_world "Hello, World!"
        locale-tui add greeting "Welcome" -m app
        locale-tui add test_key "Test" --skip-translate
    """
    config = load_config()

    # Select module
    if module:
        selected_module = next((m for m in config.modules if m.name == module), None)
        if not selected_module:
            click.echo(f"Error: Module '{module}' not found", err=True)
            click.echo(f"Available modules: {', '.join(m.name for m in config.modules)}", err=True)
            sys.exit(1)
    else:
        if not config.modules:
            click.echo("Error: No modules defined in the configuration file", err=True)
            sys.exit(1)
        selected_module = config.modules[0]

    click.echo(f"Using module: {selected_module.name}")

    # Get source language
    source_lang = config.get_source_language()
    if not source_lang:
        click.echo("Error: No source language configured", err=True)
        sys.exit(1)

    # Resolve res directory
    res_dir = config.project_root / selected_module.res_path
    if not res_dir.exists():
        click.echo(f"Error: Resource directory does not exist: {res_dir}", err=True)
        sys.exit(1)

    # Add entry to source language file
    source_file = res_dir / "values" / "strings.xml"
    click.echo(f"Adding entry to {source_file.relative_to(config.project_root)}...")

    try:
        StringsXmlParser.update_entry(source_file, key, value)
        click.echo(f"✓ Added entry: {key} = {value}")
    except Exception as e:
        click.echo(f"Error: Failed to add entry - {e}", err=True)
        sys.exit(1)

    # Translate to other languages
    if not skip_translate:
        target_languages = [lang.code for lang in config.languages if not lang.is_source]

        if not target_languages:
            click.echo("No target languages configured; skipping translation.")
            return

        click.echo(f"Translating into {len(target_languages)} languages...")

        # Create entry for translation
        entry = TranslationEntry(key=key, translations={"values": value})

        async def translate_async():
            translator = AITranslator(config)

            async def translate_one(lang_code: str):
                lang_name = config.get_language_name(lang_code)

                try:
                    translations = await translator.translate_batch(
                        {key: value}, lang_name
                    )

                    if key in translations:
                        return lang_code, lang_name, translations[key], None
                    return lang_code, lang_name, None, "Translation failed (no result returned)"
                except Exception as e:
                    return lang_code, lang_name, None, str(e)

            tasks = [translate_one(lang_code) for lang_code in target_languages]
            results = await asyncio.gather(*tasks)

            for lang_code, lang_name, translated_value, error in results:
                click.echo(f"Translating to {lang_name}...", nl=False)

                if error:
                    click.echo(f" ✗ Error: {error}", err=True)
                    continue

                entry.set_translation(lang_code, translated_value)

                # Save to file
                target_file = res_dir / lang_code / "strings.xml"
                StringsXmlParser.update_entry(target_file, key, translated_value)

                click.echo(f" ✓ {translated_value}")

        asyncio.run(translate_async())
        click.echo("Done!")


@cli.command()
@click.argument("key")
@click.argument("value")
@click.option(
    "--lang",
    "-l",
    default=None,
    help="Language code (e.g. values, values-zh, values-ja); defaults to the source language",
)
@click.option(
    "--module",
    "-m",
    default=None,
    help="Module name (defaults to the first module in config)",
)
def set(key: str, value: str, lang: str, module: str):
    """Manually set the value of an entry for a given language

    \b
    Examples:
        locale-tui set hello_world "你好，世界！" -l values-zh
        locale-tui set greeting "Welcome" -l values
        locale-tui set test_key "テスト" -l values-ja -m app
    """
    config = load_config()

    # Select module
    if module:
        selected_module = next((m for m in config.modules if m.name == module), None)
        if not selected_module:
            click.echo(f"Error: Module '{module}' not found", err=True)
            click.echo(f"Available modules: {', '.join(m.name for m in config.modules)}", err=True)
            sys.exit(1)
    else:
        if not config.modules:
            click.echo("Error: No modules defined in the configuration file", err=True)
            sys.exit(1)
        selected_module = config.modules[0]

    # Resolve language directory
    if lang is None:
        lang = "values"  # Default to source language

    # Resolve res directory
    res_dir = config.project_root / selected_module.res_path
    if not res_dir.exists():
        click.echo(f"Error: Resource directory does not exist: {res_dir}", err=True)
        sys.exit(1)

    # Target file
    target_file = res_dir / lang / "strings.xml"
    lang_name = config.get_language_name(lang) if lang != "values" else "Source language"

    click.echo(f"Setting {lang_name} entry: {key} = {value}")
    click.echo(f"Target file: {target_file.relative_to(config.project_root)}")

    try:
        StringsXmlParser.update_entry(target_file, key, value)
        click.echo("✓ Set successfully")
    except Exception as e:
        click.echo(f"Error: Failed to set entry - {e}", err=True)
        sys.exit(1)


@cli.command()
@click.option(
    "--module",
    "-m",
    default=None,
    help="Module name (defaults to the first module in config)",
)
def list_keys(module: str):
    """List the keys of all locale entries

    \b
    Examples:
        locale-tui list-keys
        locale-tui list-keys -m app
    """
    config = load_config()

    # Select module
    if module:
        selected_module = next((m for m in config.modules if m.name == module), None)
        if not selected_module:
            click.echo(f"Error: Module '{module}' not found", err=True)
            sys.exit(1)
    else:
        if not config.modules:
            click.echo("Error: No modules defined in the configuration file", err=True)
            sys.exit(1)
        selected_module = config.modules[0]

    # Resolve res directory
    res_dir = config.project_root / selected_module.res_path
    source_file = res_dir / "values" / "strings.xml"

    if not source_file.exists():
        click.echo(f"Error: Source file does not exist: {source_file}", err=True)
        sys.exit(1)

    # Parse and display
    entries = StringsXmlParser.parse(source_file)

    click.echo(f"Module '{selected_module.name}' has {len(entries)} entries:")
    click.echo()

    for key in sorted(entries.keys()):
        value = entries[key]
        # Truncate long values
        if len(value) > 60:
            value = value[:57] + "..."
        click.echo(f"  {key:40} {value}")


def main():
    """Main entry point."""
    cli()


if __name__ == "__main__":
    main()
