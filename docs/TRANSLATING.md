# Translating PowerFast Downloader (C-0235, NFR-L10N-05)

Arabic and English are complete and are kept in step by CI (the build fails on a missing key).

1. Interface texts live in `*/src/main/res/values*/strings*.xml`. In `:app` the default folder `values/` is Arabic and
   `values-en/` is English; library modules use English in `values/` and Arabic in `values-ar/`.
2. To add a language, copy every `strings*.xml` of the English set into a new folder `values-<code>/` (for example
   `values-fr/`) in the same module and translate the values only. Keep the `name` attributes, the placeholders
   (`%1$s`, `%2$d`) and the escapes (`\'`, `\n`) unchanged.
3. Add the language code to `app/src/main/res/xml/locales_config.xml` so that it appears in the system and in-app
   language pickers.
4. Rules: plain words, no machine translation without review, file names / URLs / sizes stay untranslated, right-to-left
   languages need no extra work (the layout mirrors by itself).
5. Send the files to the maintainers as a patch or pull request. A second speaker of the language reviews every text
   before it is merged.

In the app: More → Interface → Help translate shows these steps.
