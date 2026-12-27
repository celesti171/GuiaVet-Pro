# GuiaVet Pro

Aplicativo Android nativo em português, feito em Kotlin e XML. Organiza fichas de medicamentos veterinários e calcula orçamentos de telas.

## Recursos

- Medicamentos: cadastro, edição, exclusão, busca por nome, princípio ativo ou uso, filtro por categoria, favoritos, espécies, indicação registrada pelo usuário, alertas e fotos por arquivo ou URL HTTPS.
- Backup de medicamentos por JSON: exportação e importação pelo seletor de arquivos Android. A importação adiciona novas fichas sem substituir as existentes. Limite de 20 MB por backup e 2.000 fichas por importação.
- Calculadora: m² (largura × comprimento), metro linear (comprimento) ou rolo fechado (unidades).
- Sobra: quantidade base × (1 + sobra/100). A quantidade de m²/metros é arredondada para cima a duas casas; os rolos são arredondados para cima a unidades inteiras. Total = quantidade final × preço unitário + extras, arredondado a centavos.
- Orçamentos: cadastro, edição, exclusão e compartilhamento de texto via WhatsApp ou menu do Android.
- Armazenamento SQLite no aparelho, sem conta, sem backend e sem catálogo clínico pré-preenchido. O arquivo exportado pode conter as fichas e fotos em texto JSON; guarde-o em local privado.
- As fotos por URL só são baixadas quando o usuário toca em carregar foto. Não fornecemos recomendação clínica ou posologia.

## Gerar APK no GitHub (inclusive pelo celular)

1. Abra a aba **Actions** do repositório.
2. Selecione o workflow **Build APK** e a execução correspondente ao último commit. Se necessário, use **Run workflow** na branch main.
3. Aguarde os testes, lint e build. Se a execução estiver verde, abra a seção **Artifacts**.
4. Baixe **GuiaVet-Pro-debug**, extraia o ZIP e instale o arquivo `app-debug.apk` no aparelho Android (6.0 ou mais recente).
5. O APK debug é apenas para testes. O Android pode solicitar autorização para instalar desse gerenciador de arquivos; não desative proteções globais. Não há publicação automática em loja.

## Desenvolvimento

Use JDK 17, Gradle 8.9, SDK Android 35 e Android Gradle Plugin 8.7.3. O workflow instala a versão de Gradle especificada, sem depender de arquivos binários de wrapper.

No Android Studio, abra a raiz do repositório e sincronize usando Gradle 8.9. Para linha de comando, instale essa versão de Gradle e as plataformas Android necessárias:

```sh
gradle testDebugUnitTest lintDebug assembleDebug
```

Saída: `app/build/outputs/apk/debug/app-debug.apk`.
Os testes em `QuoteCalculatorTest` cobrem área, metro linear, arredondamento de rolos, vírgula decimal e validação de entradas.

## Organização

- `MainActivity`: menu inicial.
- `MedicamentosActivity`: fichas, filtros, fotos e backups.
- `CalculadoraActivity`: cálculos e orçamentos.
- `DatabaseHelper`: persistência local.
- `QuoteCalculator`: regras de cálculo sem dependências Android.
- `PhotoTools`: carregamento e compactação de imagens.
- `res/layout/activity_shell.xml`: estrutura de interface XML e tema.

### Formato de backup v1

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
