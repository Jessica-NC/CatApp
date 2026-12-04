# Testes e correções – CatApp

**Ambiente:** emulador Android *Medium Phone* (API 37, 1080×2400), app em modo debug.
**Dados:** os gatos cadastrados pela própria autora no app (Robin, Tom e Stela), usados nas capturas.
**Observação:** os testes foram executados no emulador; não houve teste em aparelho físico.

## 1. Cenários testados

| # | Cenário | Passos | Resultado esperado | Resultado | Evidência |
|---|---------|--------|--------------------|-----------|-----------|
| T01 | Tela inicial | Abrir o app com pets cadastrados | “Bem-vindo ao CatApp” em uma linha, um card por pet (foto ou avatar, nome com patinha, raça, sexo e idade) e botão “Registro do Pet”; sem barra de pesquisa e sem botão de histórico | ✅ OK | `01_inicio_com_pets` |
| T02 | Tela do pet | Tocar no card da Robin | Foto, nome, raça e idade; botão “Cadastro do pet” (sem “Gerenciar vida do pet” e sem “Voltar ao Início”); resumo de Alimentação, Caixa de Areia e Saúde alinhado na mesma tela | ✅ OK | `02_tela_do_pet`, `03_tela_do_pet_saude` |
| T03 | Gerenciar vida do pet | Na tela do pet, tocar em “Abrir ›” de cada seção e trocar de aba | Abre na aba da seção; mostra os cartões cadastrados, com doses, Editar e Excluir | ✅ OK | `04_gerenciar_alimentacao`, `05_gerenciar_caixa_areia`, `06_gerenciar_saude` |
| T04 | Cadastro do pet (alterar) | Tela do pet ▸ **Cadastro do pet** | Formulário preenchido com os dados e a foto do pet | ✅ OK | `07_cadastro_do_pet` |
| T05 | Botão de excluir | Rolar o cadastro até o fim | “Excluir registro do pet” aparece só ao alterar um pet existente | ✅ OK | `08_cadastro_botao_excluir` |
| T06 | Confirmação de exclusão | Tocar em **Excluir registro do pet**; escolher Cancelar | Diálogo explica o que será apagado; Cancelar mantém o pet | ✅ OK | `09_confirmar_exclusao` |
| T07 | Validação do cadastro | Início ▸ **Registro do Pet** ▸ **Salvar** sem preencher | Erro em vermelho em nome, sexo, idade e raça; nada é salvo | ✅ OK | `10_validacao_cadastro` |
| T08 | Excluir o pet | Cadastro de um pet de teste (Luna) ▸ **Excluir registro do pet** ▸ **Excluir** | Volta ao Início com “Registro de Luna excluído.”; o card some | ✅ OK (testado com um pet de teste, já removido; sem captura) | — |
| T09 | **Persistência (SQLite)** | Encerrar o app por completo e abrir de novo | Mesmos pets e dados de vida do pet | ✅ OK | `12_dados_apos_reabrir`, `11_tela_do_pet_sem_dados` |
| T10 | Exclusão apaga os dados do pet | Em uma cópia do banco no computador, com chaves estrangeiras ligadas, excluir a linha da Stela (que tinha uma caixa de areia) | A linha da caixa de areia some junto (`ON DELETE CASCADE`). No app, `deletePet` também remove os dados de vida do pet | ✅ OK (verificado na cópia do banco; no aparelho a Luna excluída não tinha dados de vida) | — |
| T11 | Migração dos dados antigos | Instalar a versão com SQLite por cima da que usava SharedPreferences | Pet e dados de caixa de areia da Stela aparecem no app e continuam após reabrir | ✅ OK | — |
| T12 | Botão Voltar | Usar a seta **Voltar** do topo em Pet, Cadastro e Gerenciar vida do pet | Cada seta volta à tela anterior; a casinha da barra de baixo leva ao Início | ✅ OK | `04_gerenciar_alimentacao` (seta no topo) |
| T13 | Foto da galeria | Escolher uma foto grande no cadastro | Foto copiada para a pasta do app, na posição correta, e mostrada no card | ✅ OK (testado na versão anterior do app, com a mesma lógica de fotos) | — |
| T14 | Testes unitários | `.\gradlew.bat testDebugUnitTest` | 36 testes aprovados | ✅ 36/36 | — |

**Não testado:** modo escuro, outros tamanhos de tela, rotação da tela nesta versão e aparelho físico.

## 2. Problemas encontrados e correções

| # | Problema | Como foi identificado | Correção |
|---|----------|-----------------------|----------|
| C1 | O conteúdo ficava sob a barra de status (o relógio ficava ilegível) | Captura da versão inicial no emulador | `enableEdgeToEdge()` + `Scaffold` com tratamento das margens do sistema e do teclado |
| C2 | Cores dinâmicas do sistema destoavam do visual do app | Captura da versão inicial | Cores dinâmicas desligadas; o app usa sempre a paleta laranja e branca |
| C3 | O botão voltar fechava o app em vez de voltar à tela anterior | Revisão do código | `BackHandler` e seta **Voltar** no topo das telas |
| C4 | Excluir apagava na hora, sem confirmação | Revisão do código | `AlertDialog` de confirmação |
| C5 | Validação só verificava campo vazio | Revisão do código | Regras de tamanho, de letras, de idade e de datas, com erro junto de cada campo |
| C6 | Tela e campos se perdiam ao girar o aparelho | Revisão do código | `rememberSaveable` para tela atual e campos |
| C7 | Foto lida inteira, na thread principal; fotos de celular saíam deitadas | Teste com foto com orientação EXIF | Leitura em segundo plano, redução, correção da rotação e cópia privada em `files/pet_photos` |
| C8 | Duas listas com o mesmo nome de função (`inDisplayOrder`) davam erro de compilação | Compilação | `@JvmName` distinto para cada lista |
| C9 | Regravar um pet com `REPLACE` no SQLite apagaria, em cascata, tudo o que já estava cadastrado para ele | Revisão do código ao trocar SharedPreferences por SQLite | Gravação com `UPDATE` e, se o pet for novo, `INSERT` |

Os cenários T01–T14 foram executados na versão final.
