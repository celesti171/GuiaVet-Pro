# GuiaVet Pro

Aplicativo Android nativo em português, feito em Kotlin e XML. Organiza fichas de medicamentos veterinários e calcula orçamentos de telas.

## Catálogo experimental (v0.3.0)

A tela Medicamentos agora separa o catálogo inicial das fichas pessoais. O catálogo é fixo nesta versão, pesquisável pelos filtros, e não altera os registros existentes nem os backups. É possível criar uma cópia pessoal editável de cada ficha e substituir ou selecionar uma imagem.

- Colosso Pour On: resumo da bula Ourofino, referência matemática por peso, limite máximo conforme bula e informações de carência.
- Defenza (MSD): apresentações por faixa de peso, condicionadas à conferência da marca e do rótulo. A ferramenta não calcula combinações para cães acima de 56 kg.
- RealPET e Ivermectina Gold 1,5%: fichas pendentes, sem dose automática e sem imagem de outro produto.
- As imagens oficiais do Colosso e do Defenza são carregadas de URLs dos fabricantes ao abrir suas fichas, com opção de tentar novamente; dependem da conexão.
- Os cálculos exigem peso, idade mínima e confirmação de conferência do produto e orientação veterinária. Não fornecem prescrição, diagnóstico ou garantia de adequação clínica.

Fontes consultadas:

- [Bula Colosso Pour On — Ourofino](https://hmg-institucional.ourofino.com/wp-content/uploads/2024/07/BUL_50006733_50006736_50006738_0325_OF00_KIT_COLOSSO_POUR_ON_PP-VD-1.pdf).
- [Defenza — MSD Saúde Animal](https://www.msd-saude-animal.com.br/produto/defenza/), resumo de bula e tabela de dosagem.

Testes adicionados: `CatalogDoseCalculatorTest` (limite de volume, faixas de comprimidos, entradas inválidas e limites de peso).

## Recursos

- Medicamentos: cadastro, edição, exclusão, busca por nome, princípio ativo ou uso, filtro por categoria, favoritos, espécies, indicação registrada pelo usuário, alertas e fotos por arquivo ou URL HTTPS.
- Backup de medicamentos por JSON: exportação e importação pelo seletor de arquivos Android. A importação adiciona novas fichas sem substituir as existentes. Limite de 20 MB por backup e 2.000 fichas por importação.
- Calculadora: m² (largura × comprimento), metro linear (comprimento) ou rolo fechado (unidades).
- Sobra: quantidade base × (1 + sobra/100). A quantidade de m²/metros é arredondada para cima a duas casas; os rolos são arredondados para cima a unidades inteiras. Total = quantidade final × preço unitário + extras, arredondado a centavos.
- Orçamentos: cadastro, edição, exclusão e compartilhamento de texto via WhatsApp ou menu do Android.
- Painel administrativo local: PIN definido pelo usuário, bloqueio temporário após cinco tentativas, totais, backup completo e acesso ao histórico de versões. O PIN protege o painel, não restringe as telas normais nem criptografa o banco.
- Armazenamento SQLite no aparelho, sem conta, sem backend e com catálogo experimental separado dos dados pessoais. O arquivo exportado pode conter as fichas e fotos em texto JSON; guarde-o em local privado.
- As fotos das fichas pessoais são baixadas quando o usuário toca em carregar foto. O catálogo experimental consulta imagens oficiais e oferece cálculos de referência de bula, sem prescrever tratamentos.

## Gerar APK no GitHub (inclusive pelo celular)

1. Abra a aba **Actions** do repositório.
2. Selecione o workflow **Build APK** e a execução correspondente ao último commit. Se necessário, use **Run workflow** na branch main.
3. Aguarde os testes, lint e build. Se a execução estiver verde, abra a seção **Artifacts**.
4. Baixe **GuiaVet-Pro-assinado**, extraia o ZIP e instale o arquivo `GuiaVet-Pro-assinado.apk` no aparelho Android (6.0 ou mais recente).
5. O APK assinado da branch main tem assinatura permanente. O Android pode solicitar autorização para instalar desse gerenciador de arquivos; não desative proteções globais. Não há publicação automática em loja.

## Desenvolvimento

Use JDK 17, Gradle 8.9, SDK Android 35 e Android Gradle Plugin 8.7.3. O workflow instala a versão de Gradle especificada, sem depender de arquivos binários de wrapper.

No Android Studio, abra a raiz do repositório e sincronize usando Gradle 8.9. Para linha de comando, instale essa versão de Gradle e as plataformas Android necessárias:

```sh
gradle testDebugUnitTest lintDebug
```

A compilação release assinada roda na branch main pelo GitHub Actions.
Os testes em `QuoteCalculatorTest` cobrem área, metro linear, arredondamento de rolos, vírgula decimal e validação de entradas.

## Organização

- `MainActivity`: menu inicial.
- `AdminActivity`, `AdminPinStore`, `FullBackup`: painel local, PIN e backup unificado.
- `MedicamentosActivity`: fichas, filtros, fotos e backups.
- `CalculadoraActivity`: cálculos e orçamentos.
- `DatabaseHelper`: persistência local.
- `QuoteCalculator`: regras de cálculo sem dependências Android.
- `PhotoTools`: carregamento e compactação de imagens.
- `res/layout/activity_shell.xml`: estrutura de interface XML e tema.

### Formato de backup de medicamentos v1

```json
{"version":1,"medicamentos":[{"name":"Exemplo","active":"Princípio registrado","category":"Categoria","species":"","uses":"Uso cadastrado","alert":"","photoUrl":"","photo":"","favorite":false}]}
```

A compatibilidade com backups do HTML original inteiro não foi verificada, pois só havia um trecho disponível. A versão nativa usa valores de partida de 1,8 m, 10 m/un, R$ 18,50, 10% e R$ 0,00 recuperados do escopo anterior.

## Roteiro de teste manual

- Cadastrar, buscar, favoritar, editar e excluir uma ficha; reiniciar o app e conferir persistência.
- Selecionar foto local, exportar JSON, importar uma cópia e conferir a imagem.
- Testar foto HTTPS válida e URL indisponível.
- Calcular 1,8 × 10 m a R$ 18,50/m² com 10% de sobra: 19,80 m², R$ 366,30.
- Calcular metro linear e rolo, testar entradas inválidas, salvar, editar, compartilhar e excluir.
- Verificar abertura em tela pequena, teclado e rolagem.

Guia de organização e cálculo; não substitui a orientação de médico-veterinário.

## Atualizações assinadas (v0.2.0 em diante)

Mantenha o identificador `br.com.guiavetpro`, aumente `versionCode` a cada versão
e use sempre a mesma chave. O workflow verifica a impressão digital SHA-256
do certificado antes de disponibilizar o APK assinado.

A versão 0.1.0 foi construída com uma chave debug de CI; o primeiro APK
assinado permanente pode ser incompatível com ela. Antes de qualquer
reinstalação, exporte os medicamentos no app antigo e guarde os orçamentos
via compartilhamento. A versão 0.1.0 não tinha backup de orçamentos.
Nunca desinstale sem proteger seus dados. As próximas versões devem atualizar
a 0.2.0 sem apagar o banco, desde que tenham o mesmo certificado e versionCode maior.

No repositório, os dois segredos necessários são `GUIAVET_KEYSTORE_B64`
(keystore PKCS12 em base64) e `GUIAVET_KEYSTORE_PASSWORD`. O alias é
`guiavet-pro`. Não envie chaves ou senhas ao Git nem publique arquivos de
recuperação. A chave está fora do repositório; preserve uma cópia segura
do arquivo criptografado e da senha.

## Painel administrativo e backup completo

Na tela inicial, toque em **Abrir painel administrativo**. Configure um PIN
de 6 a 12 dígitos e confirme. Ele é armazenado como hash PBKDF2 com sal
aleatório; após cinco erros o painel bloqueia por 30 segundos.
O PIN não fornece recuperação remota; mantenha-o em local seguro.

O backup completo (formato v2) reúne medicamentos, fotos, favoritos e
orçamentos, até 20 MB e 2.000 registros de cada tipo. A restauração
adiciona apenas IDs ausentes em uma transação; não sobrescreve registros
existentes e não inclui a configuração do PIN ou a chave de assinatura.
O backup antigo v1 continua funcionando pela tela Medicamentos.
