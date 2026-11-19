# Translating PowerFast

The product UI ships in Arabic and English. Community contributors can propose a locale in a pull request.

1. Start from the string keys in each module's `src/main/res/values/` directory. Add matching files under Android's locale qualifier (for example `values-fr`). Translate visible text and accessibility descriptions, preserve formatting placeholders, and use the plural rules for the language.
2. Add the locale to the app's `res/xml/locales_config.xml`. Review the language options in Settings when making the locale available on older Android versions.
3. Select the language on an emulator. Open Downloads, Add, Details, Settings, the browser and notifications. Test long file names and mixed right-to-left and left-to-right text at the largest font scale. Include the locale, screenshots and any remaining untranslated keys in the pull request.
4. A fluent reviewer checks the wording and accessibility labels. CI should assemble the app and report missing resources and formatting errors before release.
