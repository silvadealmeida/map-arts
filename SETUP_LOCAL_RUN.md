# 🚀 Setup Local - Rodando o Branch `new_ui`

## ✅ Configuração Atual

A migração de **Mapbox para MapTiler/MapLibre** já foi concluída e commitada.

### Branches e Commits
- **Branch Atual**: `new_ui`
- **Commit da Migração**: `cdc6afa` - "feat: migrate map provider from Mapbox to MapTiler/MapLibre"
- **API Key Configurada**: `MAPTILER_API_KEY` em `local.properties`

### ✅ O que já foi feito
- ✅ Migração de `MapboxApiService` → `MaplibreApiService`
- ✅ Atualização de DI (`NetworkModule`, `ViewModelModule`)
- ✅ Testes unitários atualizados
- ✅ Documentação atualizada (README.md)
- ✅ Gradle properties otimizado para Windows
- ✅ Build configuration para `MAPTILER_API_KEY`

---

## 🎯 Como Rodar no Simulador

### Opção 1: Android Studio (Recomendado - Mais Estável)

1. **Abra o Projeto**
   ```
   File → Open → C:\Users\almeida\AndroidStudioProjects\map-arts
   ```

2. **Aguarde o Gradle Sync**
   - Android Studio sincronizará as dependências automaticamente
   - A maioria dos problemas de cache do Gradle são contornados automaticamente pelo IDE

3. **Configure um Emulador (ou conecte um device)**
   - Clique em `AVD Manager` (no menu superior)
   - Crie um novo emulador ou selecione um existente
   - Inicie o emulador

4. **Clique em "Run" (Shift+F10)**
   - Selecione o emulador/device
   - O app será instalado e executado automaticamente
   - Você verá o novo visual do `new_ui` em ação!

### Opção 2: Terminal (Se necessário)
```powershell
Set-Location "C:\Users\almeida\AndroidStudioProjects\map-arts"
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:installDebug --no-daemon
```

---

## 🔑 Configurações Necessárias

### `local.properties` (já configurado)
```properties
MAPTILER_API_KEY=7JPIBLM72YSpzs7BgOAv
```
✅ Já está configurado em `C:\Users\almeida\AndroidStudioProjects\map-arts\local.properties`

### `gradle.properties` (Otimizado para Windows)
```properties
org.gradle.vfs.watch=false
org.gradle.daemon=false
org.gradle.caching=false
org.gradle.parallel=false
org.gradle.workers.max=1
android.suppressUnsupportedCompileSdk=36
```
✅ Já está configurado para evitar problemas de file locking no Windows

---

## 📱 Validar o Novo Visual

Quando o app rodar, você deve ver:
- ✅ Nova UI com Jetpack Compose
- ✅ Integração com MapTiler para mapas estáticos
- ✅ Geolocalização funcionando
- ✅ Arts sendo geradas com a nova engine reativa

---

## 🐛 Se encontrar problemas

### Problema: "Could not move temporary workspace"
- Este é um bug conhecido do Gradle 8.x no Windows
- **Solução**: Use Android Studio IDE (ele contorna automaticamente)
- Se ainda persistir: limpe `~/.gradle/caches` e tente novamente no IDE

### Problema: API Key não funciona
- Verifique se `MAPTILER_API_KEY` está em `local.properties`
- Confirme que o valor não tem aspas extras

### Problema: App não encontra o MapTiler
- Verifique se há conexão com internet no emulador
- Valide o app com `Logcat` (View → Tool Windows → Logcat)

---

## 📝 Próximos Passos

Após ver o app rodando:
1. Testar fluxos de geolocalização
2. Capturar screenshots do novo visual
3. Fazer commit de melhorias/ajustes se necessário
4. Preparar para merge/release

---

**Estado**: ✅ Pronto para Rodar  
**Data**: 2026-03-19  
**Branch**: `new_ui`  
**API Provider**: MapTiler/MapLibre

