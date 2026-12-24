package ir.persianvoice.app.tts

import org.json.JSONArray

/**
 * Converts an IPA string into the exact Piper-style ID layout used by
 * alifthi/persian-TTS's phoneme frontend:
 *
 *   ^ _ p1 _ p2 _ ... _ $
 *
 * This class does NOT perform Persian G2P/phonemization. The caller must supply
 * IPA produced by a compatible espeak-ng fa frontend. It deliberately iterates
 * Unicode code points, matching the reference Python implementation's
 * `for ch in phonemes` behavior (not longest-match tokenization).
 */
class PiperPhonemeTokenizer private constructor(
    private val symbolToId: Map<String, Int>,
    private val padId: Int,
    private val bosId: Int,
    private val eosId: Int,
) {
    data class EncodingResult(
        val ids: LongArray,
        val unknownSymbols: List<String>,
    )

    /**
     * Encodes IPA while retaining diagnostics for symbols absent from the model
     * table. Unknown symbols are skipped, matching the reference Python code.
     * Production callers should inspect unknownSymbols and log/report them.
     */
    fun encode(ipa: String): EncodingResult {
        val ids = ArrayList<Long>(ipa.codePointCount(0, ipa.length) * 2 + 3)
        val unknown = linkedSetOf<String>()
        ids += bosId.toLong()
        ids += padId.toLong()

        var offset = 0
        while (offset < ipa.length) {
            val codePoint = ipa.codePointAt(offset)
            val symbol = String(Character.toChars(codePoint))
            val id = symbolToId[symbol]
            if (id == null) {
                if (!Character.isWhitespace(codePoint) && !Character.isSpaceChar(codePoint)) unknown += symbol
            } else {
                ids += id.toLong()
                ids += padId.toLong()
            }
            offset += Character.charCount(codePoint)
        }

        ids += eosId.toLong()
        return EncodingResult(ids.toLongArray(), unknown.toList())
    }

    companion object {
        /**
         * Loads the model's own symbols.json. Do not substitute a hand-written
         * IPA alphabet: token IDs are part of the trained model contract.
         */
        fun fromSymbolsJson(json: String): PiperPhonemeTokenizer {
            val array = JSONArray(json)
            require(array.length() >= 3) { "Piper symbols table is incomplete" }

            val symbols = (0 until array.length()).map { array.getString(it) }
            require(symbols[0] == "_") { "Expected '_' at token ID 0 (PAD)" }
            require(symbols[1] == "^") { "Expected '^' at token ID 1 (BOS)" }
            require(symbols[2] == "$") { "Expected '$' at token ID 2 (EOS)" }

            val map = LinkedHashMap<String, Int>(symbols.size)
            symbols.forEachIndexed { index, symbol ->
                if (!symbol.startsWith("<unused")) {
                    require(map.put(symbol, index) == null) {
                        "Duplicate symbol in model table: $symbol"
                    }
                }
            }
            return PiperPhonemeTokenizer(
                symbolToId = map,
                padId = 0,
                bosId = 1,
                eosId = 2,
            )
        }
    }
}
