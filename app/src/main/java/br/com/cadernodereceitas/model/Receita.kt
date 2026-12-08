package br.com.cadernodereceitas.model

enum class Categoria { SALGADOS, DOCES, BEBIDAS }

data class Ingrediente(
    val nome: String,
    // Sem quantidade informada, o ingrediente vai "a gosto"
    val quantidade: String = A_GOSTO,
) {
    companion object {
        const val A_GOSTO = "a gosto"
    }
}

data class Receita(
    val id: Long = 0,
    val nome: String,
    val categoria: Categoria,
    // Receitas importadas da internet não informam o tempo
    val tempoPreparoMin: Int?,
    val rendimento: String?,
    val ingredientes: List<Ingrediente>,
    val passos: List<String>,
    val dica: String? = null,
    val favorita: Boolean = false,
    // Endereço da foto: arquivo local ("file:...") escolhido pelo usuário ou URL da receita importada
    val fotoUrl: String? = null,
    // id da receita na TheMealDB quando ela foi salva pela aba Descobrir
    val idTheMealDb: String? = null,
)

/** Item da lista de resultados da aba Descobrir. */
data class ReceitaDescoberta(
    val id: String,
    val nome: String,
    val fotoUrl: String?,
    val categoria: String?,
    val origem: String?,
)

/** Receita completa vinda da TheMealDB, exibida antes de ser salva no caderno. */
data class DetalheDescoberta(
    val id: String,
    val nome: String,
    val fotoUrl: String?,
    val categoria: String?,
    val origem: String?,
    val ingredientes: List<Ingrediente>,
    val passos: List<String>,
)

/** Converte a receita encontrada na internet em uma receita do caderno, pronta para ser salva. */
fun DetalheDescoberta.paraReceita() = Receita(
    nome = nome,
    categoria = if (categoria.equals("Dessert", ignoreCase = true)) Categoria.DOCES else Categoria.SALGADOS,
    tempoPreparoMin = null,
    rendimento = null,
    ingredientes = ingredientes,
    passos = passos,
    fotoUrl = fotoUrl,
    idTheMealDb = id,
)
