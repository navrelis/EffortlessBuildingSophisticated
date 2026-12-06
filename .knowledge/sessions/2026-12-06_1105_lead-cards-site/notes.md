# Lead #4: CF cards, wiki site

- cf-design reviewed (preview, cards 03/08, facts vs description: cooldowns, power levels, slots, tiers, versions ok) and merged (5fe8fdeb).
- wiki-site worker (Sonnet) started: static site in `site/` for Cloudflare Pages project `effortlessbuilding`.
- wiki-site reviewed (build, link check, shots home-1280 and items-390) and merged (d48d8145); deployed with wrangler to https://effortlessbuilding.pages.dev (live check: 200 on /, /build-modes/, css; 404 page works).
- CF project slug is `effortlessbuilding-remastered`; docs/RELEASING.md still has the old one.
- CF editor: check the mode combobox first (WYSIWYG stores markdown as plain text); switch to Markdown, then setContent on the visible tiptap editor, Save, hard reload to verify. Spoiler = `<div class="spoiler">` with blank lines around the markdown.
- cf-text (Sonnet) wrote the description (cards + 14 spoilers), merged 9a235e02; saved on CF. Public page was still serving the earlier raw-text save from cache at the time of writing.
- Public CF page kept showing the raw-text save through two more saves (cache). Final saved state: WYSIWYG (HTML converted by the editor from the markdown: 16 images, 14 spoilers, 22 tables). Public page verified after about 3 minutes: 16 images, 14 spoilers, 22 tables, no raw markdown.
- Site redeployed with the new CF slug (3a1dcd6f).
- User: Discord/Wiki buttons were not centred. Centred the first 3 paragraphs (title, buttons, banner) in the CF WYSIWYG editor (setTextAlign center), saved, verified public. `release/curseforge-description.md` does not carry this alignment: re-apply after any re-import.
- CF General tab: "Enable Project Pages" off, Wiki URL field empty (asked user).
