# Example Patchouli book

A small resource-pack book for a mod with id `mymod`. Copy into the mod like this:

```
book.json                         -> src/main/resources/data/mymod/patchouli_books/guide/book.json
en_us/categories/basics.json      -> src/main/resources/assets/mymod/patchouli_books/guide/en_us/categories/basics.json
en_us/entries/basics/*.json       -> src/main/resources/assets/mymod/patchouli_books/guide/en_us/entries/basics/
```

The `name`, `landing_text` and page text use lang keys so `de_de.json` can
translate them; the matching `en_us.json` lines are in `lang_en_us.json` here.
Colors follow the `rustic` style in `references/style-variants.md`. Field names
follow the Patchouli wiki; check them against the Patchouli version you build with.
