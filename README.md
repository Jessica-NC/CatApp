# CatApp 🐱

Aplicativo Android para **cuidar de gatos**: cadastra cada pet (com foto ou avatar) e registra a
alimentação, a limpeza da caixa de areia e a saúde (consultas e vacinas). Tudo fica salvo no
aparelho, em um banco **SQLite**, e continua disponível depois que o app é fechado e aberto de novo.

> Atividade Prática Final – Desenvolvimento Mobile (2026).
> Repositório: <https://github.com/Jessica-NC/CatApp>
> Autora (trabalho individual): Jessica do Nascimento Cordeiro · RU 5345789
> Turma: Fundamentos do Desenvolvimento Mobile

## Público e finalidade

- **Público-alvo:** tutores de gatos que querem acompanhar a rotina de cada animal sem depender de
  papel ou de memória (se a ração foi dada, quando é a próxima troca da areia, quando é a vacina).
- **Finalidade:** manter, para cada gato, um registro simples e confiável dos cuidados.

## Ações principais do usuário

1. **Cadastrar e manter o cadastro do pet** – nome, sexo, idade, raça e foto (da galeria ou dos
   arquivos do aparelho) ou um avatar de gato. Os campos são validados antes de salvar; o cadastro
   pode ser alterado e o pet pode ser **excluído** (com confirmação), o que apaga também tudo o que
   foi cadastrado para ele.
2. **Cuidar do pet** – em **Gerenciar vida do pet**, cadastrar, editar e excluir:
   - **Alimentação:** tipo de ração, periodicidade e horários, com marcação das doses dadas;
   - **Caixa de areia:** nível de areia, próxima troca, periodicidade e horários, com marcação das limpezas;
   - **Saúde:** consultas (agendadas ou realizadas) e vacinas (tipo, dose, data e local).
3. **Consultar tudo em um só lugar** – ao tocar no card do pet, a tela mostra, alinhados, tudo o que
   foi cadastrado em alimentação, caixa de areia e saúde.

## Telas

| Tela | O que mostra | O que o usuário faz |
|------|--------------|---------------------|
| **1. Início** | “Bem-vindo ao CatApp”, a lista **Pet Registrado** (um card por pet) e o botão “Registro do Pet” | Abre um pet (toque no card) ou cadastra um novo |
| **2. Pet** | Foto, nome, raça, sexo e idade; resumo de Alimentação, Caixa de Areia e Saúde; botão “Cadastro do pet” | Consulta tudo; toca em “Abrir ›” para ir à aba correspondente ou em “Cadastro do pet” |
| **3. Cadastro do Pet** | Formulário com nome, sexo, idade, raça e foto/avatar; botão “Excluir registro do pet” (ao alterar) | Preenche, valida, salva, cancela ou exclui |
| **4. Gerenciar vida do pet** | Três abas: Alimentação, Caixa de Areia e Saúde, com cartões, doses marcáveis, Editar e Excluir | Cadastra, edita, exclui e marca as doses |

Todas as telas, menos a inicial, têm a seta **Voltar** no topo, que leva à tela anterior, e uma
barra na parte de baixo com uma casinha que leva ao **Início**. O botão voltar do Android também
retorna à tela anterior (e fecha o app só no Início).
O fluxo completo está em [`docs/wireframes/wireframe_fluxo_navegacao.png`](docs/wireframes/wireframe_fluxo_navegacao.png).

## Persistência (SQLite)

Os dados são gravados em um banco **SQLite** (`catapp.db`, na pasta privada do app) pela classe
[`CatDatabase`](app/src/main/java/com/example/catapp/data/CatDatabase.kt), que usa `SQLiteOpenHelper`:

| Tabela | Conteúdo |
|--------|----------|
| `pets` | id, nome, sexo, idade, unidade da idade, raça, endereço da foto, avatar, ordem |
| `feeding_plans` | tipo de ração, periodicidade, horários e doses marcadas no período |
| `litter_plans` | nível de areia, próxima troca, periodicidade, horários e limpezas marcadas |
| `consultations` | local, data e especialidade |
| `vaccine_doses` | vacina, dose, situação (aplicada ou agendada), local e data |

- As quatro últimas tabelas se ligam ao pet pela coluna `pet_id` com `ON DELETE CASCADE`: ao excluir
  o pet, tudo o que era dele é removido do banco.
- Salvar, alterar, excluir e marcar doses gravam no banco na hora, dentro de uma transação; ao abrir o
  app, as tabelas são lidas de volta.
- As **fotos** ficam como arquivos na pasta do app (`files/pet_photos`); no banco fica só o endereço.
  O app reduz e corrige a rotação da foto ao copiá-la e apaga a cópia quando a foto é trocada ou o pet
  é excluído.
- Quem já usava a versão anterior (que guardava os dados em SharedPreferences) não perde nada: na
  primeira abertura, os dados antigos são copiados para o banco.

Código: [`CatDatabase.kt`](app/src/main/java/com/example/catapp/data/CatDatabase.kt),
[`PetStorage.kt`](app/src/main/java/com/example/catapp/data/PetStorage.kt) e
[`LifeStorage.kt`](app/src/main/java/com/example/catapp/data/LifeStorage.kt).

## Validação

| Campo | Regras | Mensagem de exemplo |
|-------|--------|---------------------|
| Nome do pet | obrigatório, 2 a 30 caracteres, com pelo menos uma letra | “O nome precisa conter letras.” |
| Sexo | obrigatório | “Escolha o sexo do pet.” |
| Idade | número de 1 a 30 anos, ou de 1 a 11 meses | “Em meses, use de 1 a 11. Para 1 ano ou mais, escolha Anos.” |
| Raça | obrigatória (ou SRD), 2 a 30 caracteres, com letras | “Informe a raça (ou SRD, se não tiver raça definida).” |
| Horários | formato HH:mm | “Use o formato HH:mm (por exemplo, 08:30).” |
| Datas | datas reais no formato dd/mm/aaaa; vacina aplicada não pode estar no futuro e agendada não pode estar no passado | “A data não pode ser no futuro.” |
| Local da consulta ou vacina | obrigatório, 2 a 60 caracteres | “Informe o hospital, a clínica ou o veterinário.” |

As regras estão em [`PetValidation.kt`](app/src/main/java/com/example/catapp/validation/PetValidation.kt)
e [`LifeValidation.kt`](app/src/main/java/com/example/catapp/validation/LifeValidation.kt) e têm testes
unitários. Retornos ao usuário: erro junto ao campo, mensagem de sucesso (Snackbar) após salvar, alterar
ou excluir e diálogo de confirmação antes de excluir.

## Recurso opcional: foto do pet

O usuário escolhe a foto pela galeria (seletor de mídia do Android) ou pelos arquivos do aparelho. O app
**não pede nenhuma permissão** e só acessa o arquivo escolhido. Sem foto, o pet usa um dos 8 avatares de gato.

## Ferramentas

- Android Studio, **Kotlin 2.2** e **Jetpack Compose** (Material 3)
- Android Gradle Plugin 9.5.3 · Gradle 9.6.0 · `minSdk 24` · `compileSdk/targetSdk 37`
- **SQLite** (`SQLiteOpenHelper`, API do próprio Android) para persistência

## Como abrir e executar

1. Instale o **Android Studio** (versão recente, com suporte ao AGP 9.5) e o SDK Android 37.
2. Clone o repositório e abra a pasta `CatApp` pelo Android Studio (**File ▸ Open**).
3. Aguarde o *Gradle Sync*. O projeto usa o JDK 25 (`gradle/gradle-daemon-jvm.properties`);
   se ele não estiver instalado, o Gradle o baixa automaticamente (precisa de internet na primeira vez).
4. Crie ou selecione um emulador (ou conecte um aparelho com depuração USB) e clique em **Run ▶**.

Pelo terminal, na pasta do projeto:

```powershell
.\gradlew.bat assembleDebug        # gera o APK em app\build\outputs\apk\debug
.\gradlew.bat testDebugUnitTest    # roda os 36 testes unitários
```

## Estrutura do código

```text
app/src/main/java/com/example/catapp/
├── MainActivity.kt                 # ponto de entrada (tema + navegação)
├── data/
│   ├── Pet.kt, LifeData.kt         # modelos: pet, alimentação, caixa de areia, consultas e vacinas
│   ├── Schedule.kt, BrDate.kt      # periodicidade/doses e datas dd/mm/aaaa
│   ├── LifeSort.kt, LifeTab.kt     # ordem das listas de saúde e abas
│   ├── CatDatabase.kt              # banco SQLite (tabelas, leitura e gravação)
│   ├── PetStorage.kt, LifeStorage.kt  # fachada de salvar/carregar usada pelo app
│   ├── PhotoStore.kt               # cópia, redução e limpeza das fotos dos pets
│   └── LegacyPetPrefs.kt, LegacyLifePrefs.kt  # leitura dos dados antigos (SharedPreferences)
├── validation/
│   ├── PetValidation.kt            # regras do cadastro do pet
│   └── LifeValidation.kt           # regras de horários, datas, consultas e vacinas
└── ui/
    ├── CatAppNavigation.kt         # controle de telas, estado e mensagens
    ├── screens/                    # Home, Pet, Register, Life (abas Feeding, Litter, Health)
    ├── components/                 # cards, desenhos em Canvas, barra de voltar e de início
    └── theme/                      # cores, tipografia e tema
```

## Documentação e evidências

| Item | Onde |
|------|------|
| Wireframes (PNG e SVG editável) e fluxo de navegação | [`docs/wireframes/`](docs/wireframes) |
| Capturas do app no emulador (12 imagens) | [`docs/evidencias/`](docs/evidencias) |
| Tabela de testes e correções realizadas | [`docs/TESTES.md`](docs/TESTES.md) |
| Relatório técnico (PDF) | [`docs/relatorio/Relatorio_CatApp.pdf`](docs/relatorio/Relatorio_CatApp.pdf) |
| Relatório técnico (Word, modelo da disciplina preenchido) | [`docs/relatorio/Relatorio_CatApp.docx`](docs/relatorio/Relatorio_CatApp.docx) |

As capturas de tela usam os gatos cadastrados pela autora no emulador (Robin, Tom e Stela).
