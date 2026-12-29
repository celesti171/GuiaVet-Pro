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
    val photoCredit: String = ""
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
        "Ourofino Saúde Animal • embalagem 1 L"
    ),
    IVERMECTINA(
        "Ivermectina Gold 1,5%", "Ivermectina injetável Gold 1.5%", "Ivermectina 1,5% (informada; não verificada)",
        "Antiparasitário", "A confirmar",
        "Identificação da apresentação injetável informada pelo usuário. Não foi encontrada bula que confirme essa combinação exata de nome e concentração.",
        "Injetável (via específica a confirmar)",
        "Não confundir com Gold de concentração diferente. Não calcular ou aplicar com base nesta ficha sem verificar fabricante e rótulo.",
        "A confirmar"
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
        "MSD Saúde Animal • imagem oficial das apresentações"
    );

    val hasReference: Boolean get() = sourceUrl.isNotEmpty()
    val status: String get() = when (this) {
        COLOSSO -> "Bula do fabricante localizada"
        DEFENZA -> "Bula localizada • confirme a marca"
        else -> "Identificação pendente"
    }
}
