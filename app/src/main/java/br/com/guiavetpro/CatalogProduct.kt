package br.com.guiavetpro

/**
 * Catálogo de demonstração, separado das fichas pessoais.
 * Identidades não confirmadas nunca recebem dose ou foto de outro produto.
 */
enum class CatalogProduct(
    val title: String,
    val aliases: String,
    val active: String,
    val category: String,
    val species: String,
    val uses: String,
    val administration: String,
    val warnings: String,
    val withdrawal: String,
    val sourceUrl: String = "",
    val photoUrl: String = "",
    val photoCredit: String = "",
    val sourceLabel: String = "Bula do fabricante",
    val rules: List<DoseRule> = emptyList()
) {
    REALPET(
        "RealPET", "Real Pet", "Não confirmado", "A confirmar", "A confirmar",
        "Ficha reservada para o produto informado. É necessário identificar a embalagem, fabricante e apresentação.",
        "A confirmar", "Não utilizar esta ficha para orientar tratamentos até conferir a bula correspondente.",
        "A confirmar"
    ),
    COLOSSO(
        "Colosso Pour On", "Ourofino Colosso Pour-On", "Cipermetrina 5% + clorpirifós 7%",
        "Ectoparasiticida", "Bovinos",
        "Controle de infestações por bernes, carrapatos e moscas-dos-chifres.",
        "Uso tópico pour-on; confirmar o modo de aplicação na bula.",
        "Não indicado para animais com menos de três meses, hipersensibilidade ou pele lesionada. Evitar animais debilitados, calor intenso e chuva. Segurança reprodutiva não estudada; exige orientação veterinária. Usar proteção adequada ao manusear. Não misturar com outros produtos.",
        "Abate: 69 dias. Leite: 7 dias após a última aplicação, conforme bula consultada. Confira a bula do lote.",
        "https://hmg-institucional.ourofino.com/wp-content/uploads/2024/07/BUL_50006733_50006736_50006738_0325_OF00_KIT_COLOSSO_POUR_ON_PP-VD-1.pdf",
        "https://hmg-institucional.ourofino.com/wp-content/uploads/2024/07/FR_Colosso-Pour-On-1L-v1-500x500.png",
        "Ourofino Saúde Animal • embalagem 1 L",
        rules = listOf(DoseRule("Bovinos", CatalogDoseCalculator.volume("10", "100", "50"), "Tópica pour-on", 3, "meses"))
    ),
    IVERMAX_GOLD(
        "Ivermax Gold 3,5%", "Dispec Ivermectina Gold", "Ivermectina 3,5%",
        "Endectocida", "Bovinos",
        "Controle dos parasitas indicados na bula, incluindo vermes gastrointestinais e berne.", "Injetável subcutâneo; conferir a bula.",
        "Não indicado para vacas leiteiras. Segurança em vacas prenhes não avaliada. Restrição em bovinos de corte em confinamento, semiconfinamento e terminação extensiva. Nunca utilizar em pessoas.",
        "Abate: 125 dias segundo as referências consultadas. Leite: uso não indicado. Confira a rotulagem atual.",
        "https://www.bulario.vet.br/2016/08/bula-ivermax-gold-dispec-do-brasil-ind.html",
        sourceLabel = "Reprodução de bula (2016), conferida com VetSmart; validar o rótulo atual.",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva."))
        )
    ),
    IVOMEC_GOLD(
        "Ivomec Gold 3,15%", "Boehringer ivermectina gold 3.15", "Ivermectina 3,15%",
        "Endectocida", "Bovinos",
        "Controle de nematódeos sensíveis, bernes e carrapatos em bovinos.", "Injetável subcutâneo; conferir a bula.",
        "Uso proibido em bovinos de corte em confinamento, semiconfinamento ou terminação em regime extensivo. Não usar em vacas produzindo leite para consumo humano. Nunca usar em pessoas.",
        "Abate: 101 dias após a aplicação; leite: uso proibido nas vacas produtoras de leite para consumo humano.",
        "https://www.ivomec.com.br/storage/produtos/ivomec_gold_bula_1721150269.pdf",
        sourceLabel = "Bula brasileira Boehringer Ingelheim (PDF).",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva."))
        )
    ),
    IVOMEC_INJETAVEL(
        "Ivomec Injetável 1%", "Boehringer Ivomec tradicional ivermectina", "Ivermectina 1%",
        "Endectocida", "Bovinos",
        "Controle dos parasitas internos e externos especificados na bula brasileira para bovinos.", "Injetável subcutâneo; conferir a bula.",
        "Não utilizar em vacas produzindo leite para consumo humano. Proibido em bovinos de corte em confinamento, semiconfinamento ou terminação extensiva. Não usar vias intramuscular ou intravenosa.",
        "Abate: 35 dias; leite: não usar em vacas produtoras de leite para consumo humano.",
        "https://www.ivomec.com.br/storage/produtos/ivomec_injetavel_bula_1721150354.pdf",
        sourceLabel = "Bula brasileira Boehringer Ingelheim (PDF).",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva."))
        )
    ),
    IVERMIC(
        "Ivermic 1%", "Microsules ivermectina 1 por cento", "Ivermectina 1%",
        "Endectocida", "Bovinos, ovinos e suínos",
        "Controle de vermes e de parasitas externos especificados na indicação de cada espécie.", "Injetável subcutâneo; conferir a bula.",
        "Não extrapolar para outras espécies. Conferir a bula brasileira do lote para carência e restrições de uso em animais de produção.",
        "Carência conforme rótulo e espécie; não estimada automaticamente.",
        "https://calculadorarural.com.br/produtos-veterinarios/ivermic",
        sourceLabel = "Transcrição do registro brasileiro SIPEAGRO/MAPA por Calculadora Rural; não é a bula original.",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea"),
            DoseRule("Ovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea"),
            DoseRule("Suínos", CatalogDoseCalculator.volume("1", "33"), "Subcutânea")
        )
    ),
    IVERMIN(
        "Ivermin 1%", "Calbos Biox ivermectina injetável", "Ivermectina 1%",
        "Endectocida", "Bovinos",
        "Controle de verminoses, bernes, sarnas e piolhos e auxílio no controle de carrapatos.", "Injetável subcutâneo; conferir a bula.",
        "Não usar em vacas produtoras de leite para consumo humano, nos 28 dias que antecedem o parto ou em bovinos de corte em confinamento, semiconfinamento e terminação extensiva. Conferir as demais contraindicações.",
        "Abate: 35 dias. Leite: uso proibido em produtoras para consumo humano.",
        "https://integracao.bartofil.com.br/manual-bula/Ivermin_Ivermectina_Injetavel_Calbos_1ml_107776.pdf",
        sourceLabel = "Ficha Calbos e bula Ivermin (Bartofil).",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva.", "O animal não está nos 28 dias que antecedem o parto."))
        )
    ),
    BIOMECTINA(
        "Biomectina 1%", "Biofarm ivermectina injetável", "Ivermectina 1%",
        "Endectocida", "Bovinos",
        "Controle de parasitas internos bovinos indicados na bula, como determinados vermes gastrointestinais.", "Injetável subcutâneo; conferir a bula.",
        "Não administrar em vacas leiteiras ou lactantes. Tóxico para peixes. Uso exclusivamente veterinário.",
        "Abate: 28 dias. Leite: não utilizar em fêmeas produtoras para consumo humano.",
        "https://biofarm.ideatoreamericas.com/wp-content/uploads/2023/09/Bula-Biomectina.pdf",
        sourceLabel = "Bula Biofarm (PDF).",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é vaca leiteira nem lactante."))
        )
    ),
    IVERMIC_SUPREMME(
        "Ivermic Supremme 3,5%", "Microsules Ivermic Supreme ivermectina longa ação", "Ivermectina 3,5%",
        "Endectocida", "Bovinos",
        "Controle de vermes gastrointestinais, pulmonares, berne e carrapatos indicados.", "Injetável subcutâneo; conferir a bula.",
        "Não usar em produtoras de leite para consumo humano ou bovinos de corte em confinamento, semiconfinamento ou terminação extensiva. Confirme concentração 3,5% no rótulo; outras apresentações não são equivalentes.",
        "A bula consultada declara 112 dias para abate, porém há referências divergentes. Confirme o prazo exato na bula do lote. Leite: uso proibido em produtoras para consumo humano.",
        "https://integracao.bartofil.com.br/manual-bula/Ivermic_Supremme_Inj_50ml_Microsules_134850.pdf",
        sourceLabel = "Bula brasileira Microsules 50 mL, hospedada pela Bartofil.",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva."))
        )
    ),
    IVERMIC_AD3E(
        "Ivermic + AD3E 1%", "Microsules Ivermic vitaminas A D3 E ivermectina", "Ivermectina 1% + vitaminas A, D3 e E",
        "Endectocida", "Bovinos, ovinos, caprinos e suínos",
        "Endectocida injetável associado a vitaminas; indicações variam por espécie conforme a bula.", "Injetável subcutâneo; conferir a bula.",
        "A versão brasileira consultada contém 1% de ivermectina. Não usar fórmula 1,1% nem extrapolar para equinos. Proibido em bovinos de corte em confinamento, semiconfinamento ou terminação extensiva; não indicado para animais leiteiros das espécies listadas na bula.",
        "Abate: 35 dias para as quatro espécies da bula consultada. Leite: não indicado para bovinos, ovinos e caprinos leiteiros.",
        "https://integracao.bartofil.com.br/manual-bula/Ivermic_%2B_Ad3e_500ml_Microsules_134611.pdf",
        sourceLabel = "Bula brasileira Microsules 1% (PDF Bartofil, versão MT 1160 SD V05).",
        rules = listOf(
            DoseRule("Bovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.", "O bovino não está em confinamento, semiconfinamento ou terminação extensiva.")),
            DoseRule("Ovinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.")),
            DoseRule("Caprinos", CatalogDoseCalculator.volume("1", "50"), "Subcutânea", confirmations = listOf("O animal não é de produção leiteira para consumo humano, conforme a restrição da bula.")),
            DoseRule("Suínos", CatalogDoseCalculator.volume("1", "33"), "Subcutânea")
        )
    ),
    DEFENZA(
        "Defenza (MSD)", "Defensa Defenza fluralaner", "Fluralaner",
        "Ectoparasiticida", "Cães",
        "Controle de pulgas, carrapatos, ácaros associados a sarnas e bicho-de-pé. A identificação como Defenza da MSD precisa ser conferida na embalagem.",
        "Comprimido mastigável oral em apresentações por faixa de peso.",
        "Não partir comprimidos. Segurança não estabelecida para cães abaixo de 8 semanas ou 2 kg, Collies, gestantes ou lactantes. Informar histórico de convulsões ao veterinário. Não utilizar em caso de hipersensibilidade.",
        "Não se trata de produto para animais de produção.",
        "https://www.msd-saude-animal.com.br/produto/defenza/",
        "https://www.msd-saude-animal.com.br/wp-content/uploads/sites/227/2026/05/Embalagem_Mockup3D_todas01_b69536-1.png",
        "MSD Saúde Animal • imagem oficial das apresentações",
        rules = listOf(DoseRule("Cães", DoseFormula.DefenzaTable, "Oral", 8, "semanas"))
    );

    val hasReference: Boolean get() = sourceUrl.isNotEmpty()
    val status: String get() = when (this) {
        REALPET -> "Identificação pendente"
        DEFENZA -> "Bula localizada • confirme a marca"
        IVERMIC, IVERMAX_GOLD -> "Referência técnica • confira a bula do lote"
        else -> "Bula localizada • confira o lote"
    }
}
