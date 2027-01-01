package com.powerfast.core.unique

/** R33: from a list with many versions of each game, one version per title: the preferred region, the newest revision. */
object OneVersion {
    private val TAG = Regex("[(\\[]([^)\\]]*)[)\\]]")
    private val REGIONS = mapOf(
        "usa" to "USA", "us" to "USA", "u" to "USA", "world" to "World", "w" to "World", "europe" to "Europe", "eu" to "Europe", "e" to "Europe",
        "japan" to "Japan", "jp" to "Japan", "j" to "Japan", "asia" to "Asia", "korea" to "Korea", "china" to "China", "australia" to "Australia",
        "france" to "France", "germany" to "Germany", "spain" to "Spain", "italy" to "Italy", "brazil" to "Brazil",
    )
    private val UNFINISHED = Regex("^(?:beta|proto|prototype|demo|sample|kiosk|preview|pirate|unl|aftermarket|bad|b\\d*|h\\d*|o\\d*|t\\d*).*", RegexOption.IGNORE_CASE)
    private val PART = Regex("^(?:disc|disk|cd|side|part|tape)\\b.*", RegexOption.IGNORE_CASE)
    val DEFAULT = listOf("World", "USA", "Europe", "Australia", "Japan")

    class Name(val key: String, val regions: List<String>, val revision: Int, val unfinished: Boolean)

    fun parse(fileName: String): Name {
        val base = fileName.substringAfterLast('/').replace(Regex("\\.[A-Za-z0-9]{1,5}$"), "")
        val tags = TAG.findAll(base).map { it.groupValues[1].trim() }.toList()
        val title = base.substringBefore('(').substringBefore('[').lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
            .let { t -> Regex("^(.*) (the|a|an)$").find(t)?.let { "${it.groupValues[2]} ${it.groupValues[1]}" } ?: t }
        val regions = tags.flatMap { t -> t.split(',').mapNotNull { REGIONS[it.trim().lowercase()] } }.distinct()
        val rev = tags.firstNotNullOfOrNull { t -> Regex("^(?:rev|v|version)\\s*([0-9A-Za-z.]+)$", RegexOption.IGNORE_CASE).find(t)?.groupValues?.get(1) }
        val number = rev?.let { r -> r.split('.').map { it.toIntOrNull() ?: (it.firstOrNull()?.uppercaseChar()?.minus('A')?.plus(1) ?: 0) }.fold(0) { a, v -> a * 100 + v } } ?: 0
        return Name((listOf(title) + tags.filter { PART.matches(it) }.map { it.lowercase() }).joinToString("|"), regions, number, tags.any { UNFINISHED.matches(it) })
    }

    /** The chosen items in their old order. Titles that exist only unfinished are kept. */
    fun <T> choose(items: List<T>, order: List<String> = DEFAULT, name: (T) -> String): List<T> = items.groupBy { parse(name(it)).key }.values.map { g ->
        g.minWith(compareBy<T>({ parse(name(it)).unfinished }, { i -> parse(name(i)).regions.minOfOrNull { r -> order.indexOf(r).let { if (it < 0) 50 else it } } ?: 60 }, { -parse(name(it)).revision }))
    }.let { keep -> val s = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Any?, Boolean>()).apply { addAll(keep) }; items.filter { it in s } }
}

/** R26: the files of a model on Hugging Face, as sets that belong together, with the one that fits this phone first. */
object ModelPicker {
    class Item(val path: String, val size: Long)
    /** [fits] = the phone has enough memory to run it; null when that cannot be said. */
    class Choice(val label: String, val files: List<Item>, val fits: Boolean?) { val size get() = files.sumOf { it.size } }

    private val PAGE = Regex("^https?://(?:www\\.)?huggingface\\.co/([A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+)(?:/tree/([^/?#]+))?/?(?:[?#].*)?$")
    private val NOT_MODELS = setOf("datasets", "spaces", "docs", "blog", "papers", "collections", "settings", "api", "join", "login", "models")
    private val QUANT = Regex("(?<![A-Za-z0-9])(I?Q\\d(?:_[A-Z0-9]+)*|BF16|F16|F32|TQ\\d_\\d)(?![A-Za-z0-9])", RegexOption.IGNORE_CASE)
    private val PART = Regex("-(\\d{5})-of-(\\d{5})")

    private fun page(url: String) = PAGE.find(url.trim())?.takeIf { it.groupValues[1].substringBefore('/') !in NOT_MODELS }
    fun apiUrl(url: String): String? = page(url)?.let { "https://huggingface.co/api/models/${it.groupValues[1]}/tree/${it.groupValues[2].ifEmpty { "main" }}?recursive=true" }
    fun fileUrl(url: String, path: String): String = page(url)!!.let { m ->
        "https://huggingface.co/${m.groupValues[1]}/resolve/${m.groupValues[2].ifEmpty { "main" }}/" + path.split('/').joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
    }

    fun choices(files: List<Item>, memoryBytes: Long): List<Choice> {
        // Running needs the model itself and working space; Android and other apps keep about half of the memory.
        fun fits(size: Long) = size * 5 / 4 <= memoryBytes * 55 / 100
        val gguf = files.filter { it.path.endsWith(".gguf", true) }
        val eye = gguf.filter { it.path.substringAfterLast('/').startsWith("mmproj", true) }
        val sets = (gguf - eye.toSet()).groupBy { it.path.replace(PART, "") }.map { (k, v) ->
            val quant = QUANT.findAll(k.substringAfterLast('/')).lastOrNull()?.value?.uppercase()
            Choice(quant ?: k.substringAfterLast('/'), v.sortedBy { it.path }, fits(v.sumOf { it.size }))
        }
        if (sets.isNotEmpty()) {
            // The largest one that fits has the best quality; then the smaller ones, then those that do not fit.
            val (good, large) = sets.partition { it.fits == true }
            return good.sortedByDescending { it.size } + large.sortedBy { it.size } + eye.map { Choice(it.path.substringAfterLast('/'), listOf(it), null) }
        }
        val names = files.map { it.path.substringAfterLast('/') }
        val useful = files.filter { f -> !f.path.startsWith('.') && !Regex("\\.(?:png|jpe?g|gif|webp|mp4)$", RegexOption.IGNORE_CASE).containsMatchIn(f.path) }
        // The same weights are often published twice; safetensors cannot carry code, so it is preferred.
        val hasSafe = names.any { it.endsWith(".safetensors") }
        val slim = if (hasSafe) useful.filter { !Regex("\\.(?:bin|pt|pth|ckpt|h5|msgpack|onnx)$").containsMatchIn(it.path) } else useful
        if (slim.isEmpty()) return emptyList()
        val label = when { "adapter_config.json" in names -> "LoRA"; "model_index.json" in names -> "Diffusers"; else -> "Model" }
        return listOf(Choice(label, slim, if (label == "Model") fits(slim.sumOf { it.size }) else null))
    }
}
