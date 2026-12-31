package com.example.data

import java.text.Normalizer

enum class GameStage {
    WELCOME,
    ROLLING_TO_SIDE,
    READING_SIDE,
    CHALLENGE_SIDE,
    EXPLODING_FINAL,
    COMPLETED_REVEAL
}

data class SurpriseConfig(
    val wifeName: String = "Amor",
    val couplePhotoPath: String? = null,
    val finalDeclaration: String =
        "Um ano inteiro ao seu lado me ensinou que lar não é um lugar no mapa — é o som da sua risada no fim do dia, o seu abraço que desacelera o mundo e a certeza tranquila de que escolho você outra vez, todos os dias. Obrigado por fazer da nossa vida a história mais bonita que eu já vivi. Feliz 1 ano de casamento, meu amor.",
    val side1Question: String = "Em que dia a gente se conheceu?",
    val side1CorrectDate: String = "14/06/2023",
    val side1WrongDate1: String = "02/04/2023",
    val side1WrongDate2: String = "27/08/2023",
    val side1WrongDate3: String = "19/11/2022",
    val side1Hint: String = "Pensa com carinho naquela semana especial que mudou a nossa história...",
    val side1SuccessMessage: String = "Você lembra. Eu nunca esqueci.",
    val side2Prompt: String = "No meio destas imagens, encontre a nossa foto.",
    val side2Hint: String = "Olha de pertinho com o coração — tem um sorriso inesquecível aí.",
    val side2SuccessMessage: String = "Em qualquer lugar do mundo, meus olhos sempre encontram você.",
    val side2NextClue: String = "O próximo lado guarda o que eu mais amo em você.",
    val side3Prompt: String = "O que eu mais amo em você é...",
    val side3CorrectAnswer: String = "O seu jeito de transformar qualquer dia comum em lar",
    val side3FunnyOption1: String = "A sua habilidade de roubar a coberta de madrugada",
    val side3FunnyOption2: String = "Os 40 minutos escolhendo filme para dormir em 5",
    val side3FunnyOption3: String = "Dizer 'estou pronta em 2 minutos' e ainda passar perfume",
    val side3Hint: String = "Esses outros até são fofos e engraçados... mas tem uma opção que fala direto do meu coração.",
    val side3SuccessMessage: String = "É isso — e mais mil detalhes seus que eu amo descobrir todos os dias.",
    val side4Instruction: String = "Me dê um abraço agora",
    val side4Subtitle: String = "Enquanto me abraça de verdade, segure o coração aqui na tela até o brilho dourado fechar.",
    val side4SuccessMessage: String = "Esse abraço continua sendo o meu lugar favorito no mundo inteiro.",
    val side5Riddle: String = "Onde o nosso coração bateu mais forte no dia em que dissemos 'sim' para a vida toda?",
    val side5Answer: String = "altar",
    val side5Hint: String = "Começa com a letra A... foi bem na hora de trocar as alianças.",
    val side5SuccessMessage: String = "Você decifrou a pista! Agora o último lado está pronto para abrir.",
    val side6Prompt: String = "Os 6 lados acenderam. Toque no dado para revelar a surpresa."
) {
    fun displayName(): String = wifeName.trim().ifEmpty { "Amor" }

    fun side1Options(): List<String> {
        val list = listOf(
            side1CorrectDate.trim(),
            side1WrongDate1.trim(),
            side1WrongDate2.trim(),
            side1WrongDate3.trim()
        ).filter { it.isNotEmpty() }.distinct()
        return if (list.size < 2) {
            listOf(side1CorrectDate.ifEmpty { "14/06/2023" }, "02/04/2023", "27/08/2023", "19/11/2022").distinct()
        } else list
    }

    fun side3Options(): List<String> {
        val list = listOf(
            side3CorrectAnswer.trim(),
            side3FunnyOption1.trim(),
            side3FunnyOption2.trim(),
            side3FunnyOption3.trim()
        ).filter { it.isNotEmpty() }.distinct()
        return if (list.size < 2) {
            listOf(
                side3CorrectAnswer.ifEmpty { "O seu jeito de transformar qualquer dia comum em lar" },
                "A sua habilidade de roubar a coberta de madrugada",
                "Os 40 minutos escolhendo filme para dormir em 5"
            ).distinct()
        } else list
    }

    fun checkSide5Answer(userInput: String): Boolean {
        val expectedRaw = normalizeForMatch(side5Answer)
        val inputRaw = normalizeForMatch(userInput)
        if (inputRaw.isEmpty() || expectedRaw.isEmpty()) return false
        if (inputRaw == expectedRaw) return true
        if (inputRaw.contains(expectedRaw)) return true
        val expectedWords = expectedRaw.split(" ").filter { it.length >= 3 }
        if (expectedWords.isNotEmpty() && expectedWords.all { inputRaw.contains(it) }) return true
        return false
    }
}

fun normalizeForMatch(text: String): String {
    val decomposed = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
    val withoutAccents = decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return withoutAccents.replace(Regex("[^a-z0-9\\s]"), " ").replace(Regex("\\s+"), " ").trim()
}

data class GameProgress(
    val stage: GameStage = GameStage.WELCOME,
    val currentSide: Int = 1,
    val litSides: Set<Int> = emptySet(),
    val hasReadCurrentSide: Boolean = false,
    val hasEverCompleted: Boolean = false,
    val musicEnabled: Boolean = true
)

data class SideStory(
    val side: Int,
    val title: String,
    val readingText: String,
    val buttonLabel: String
)

fun getSideStory(side: Int, config: SurpriseConfig): SideStory {
    val name = config.displayName()
    return when (side) {
        1 -> SideStory(
            side = 1,
            title = "Pergunta da Memória",
            readingText = "$name, cada história grande começa com um pequeno dia comum que vira eterno. Vamos começar voltando lá no início de nós dois.",
            buttonLabel = "Li e estou pronta"
        )
        2 -> SideStory(
            side = 2,
            title = "A Foto Certa",
            readingText = "Um lado já brilha em dourado! Agora, $name, quero ver se você encontra o nosso pedaço favorito em meio às outras imagens.",
            buttonLabel = "Li e estou pronta"
        )
        3 -> SideStory(
            side = 3,
            title = "Complete a Frase",
            readingText = "Você me faz sorrir todos os dias, $name. Nesse lado eu misturei umas verdades engraçadas com aquilo que eu guardo bem fundo no peito.",
            buttonLabel = "Li e estou pronta"
        )
        4 -> SideStory(
            side = 4,
            title = "Desafio de Verdade",
            readingText = "Agora é hora de sair um pouquinho da tela, $name. Esse lado só acende com algo que nenhum aplicativo consegue substituir.",
            buttonLabel = "Li e estou pronta"
        )
        5 -> SideStory(
            side = 5,
            title = "A Pista",
            readingText = "Falta muito pouco para o dado revelar o que está lá dentro, $name. Leia a charada com calma e escreva o que o coração lembrar.",
            buttonLabel = "Li e estou pronta"
        )
        else -> SideStory(
            side = 6,
            title = "O Dado Vai Abrir",
            readingText = "Você cumpriu todos os desafios até aqui, $name. O dado mágico agora guarda todo o brilho deste nosso primeiro ano de casamento.",
            buttonLabel = "Li e quero abrir"
        )
    }
}
