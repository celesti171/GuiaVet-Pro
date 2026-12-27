package br.com.guiavetpro

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout

class AdminActivity : ScreenActivity() {
    private val pins by lazy { AdminPinStore(this) }
    private var unlocked = false
    private var pendingRequest = 0
    private var pickerStartedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        unlockScreen()
    }

    override fun onResume() {
        super.onResume()
        if (!unlocked) unlockScreen()
    }

    override fun onStop() {
        // Relock whenever leaving the panel, except for a short, explicit file selection.
        if (pendingRequest == 0 || SystemClock.elapsedRealtime() - pickerStartedAt > PICKER_TIMEOUT) unlocked = false
        super.onStop()
    }

    private fun pinField(parent: LinearLayout, label: String): EditText =
        field(parent, label, numeric = true, maxLength = 12).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            transformationMethod = PasswordTransformationMethod.getInstance()
            isSaveEnabled = false
        }

    private fun unlockScreen() {
        unlocked = false
        page("Painel administrativo")
        val c = card(top = 0)
        val existing = pins.configured()
        add(c, text(if (existing) "Acesso protegido" else "Crie seu PIN", 24, ink, true))
        add(c, text(if (existing) "Digite o PIN para abrir as ferramentas administrativas."
            else "Defina um PIN de 6 a 12 números. Não existe PIN padrão ou recuperação automática.", 15, muted), 8)
        val pin = pinField(c, "PIN")
        val confirmation = if (!existing) pinField(c, "Confirmar PIN") else null
        val message = text("", 13, muted)
        add(c, message, 8)
        fun showError(value: String) { message.text = value; pin.text.clear() }
        add(c, button(if (existing) "Entrar" else "Criar PIN") {
            val input = pin.text.toString()
            try {
                if (existing) {
                    when (pins.verify(input)) {
                        AdminPinStore.Check.VALID -> { unlocked = true; dashboard() }
                        AdminPinStore.Check.INVALID -> showError("PIN incorreto.")
                        AdminPinStore.Check.LOCKED -> showError("Aguarde ${pins.secondsRemaining().coerceAtLeast(1)} segundos e tente novamente.")
                    }
                } else {
                    if (!PinCrypto.valid(input)) { showError("Use de 6 a 12 números."); return@button }
                    if (input != confirmation?.text?.toString()) { message.text = "Os PINs não coincidem."; return@button }
                    pins.create(input)
                    unlocked = true
                    dashboard()
                }
            } catch (_: Exception) { showError("Não foi possível concluir o acesso.") }
        }, 12)
        add(content, text("O PIN protege este painel no aparelho. As funções normais do aplicativo continuam disponíveis.", 13, muted), 18)
    }

    @Suppress("DEPRECATION")
    private fun dashboard() {
        if (!unlocked) { unlockScreen(); return }
        page("Painel administrativo", back = { lock() })
        val overview = card(top = 0).apply { background = rounded(Color.rgb(20, 83, 45), 18) }
        add(overview, text("Visão geral", 24, Color.WHITE, true))
        val medicines = db.list(DatabaseHelper.MEDICINE)
        val quotes = db.list(DatabaseHelper.QUOTE)
        add(overview, text("${medicines.size} medicamentos  •  ${quotes.size} orçamentos", 16, Color.WHITE, true), 9)
        add(overview, text("${medicines.count { it.optBoolean("favorite") }} medicamentos favoritos", 14, Color.rgb(220, 252, 231)), 5)

        val management = card()
        add(management, text("Gerenciar dados", 20, ink, true))
        add(management, button("Medicamentos") { startActivity(Intent(this, MedicamentosActivity::class.java)) }, 12)
        add(management, button("Orçamentos", false) { startActivity(Intent(this, CalculadoraActivity::class.java)) }, 8)

        val backup = card()
        add(backup, text("Backup completo", 20, ink, true))
        add(backup, text("Salve medicamentos, favoritos, fotos e orçamentos em um único arquivo JSON. A restauração adiciona registros ausentes sem substituir os atuais.", 14, muted), 6)
        add(backup, button("Exportar backup") {
            pick(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "guiavet-backup-completo.json")
            }, EXPORT)
        }, 12)
        add(backup, button("Restaurar backup", false) {
            pick(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "application/json"
            }, RESTORE)
        }, 8)

        val versions = card()
        val info = packageManager.getPackageInfo(packageName, 0)
        val code = if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        add(versions, text("Versão instalada", 20, ink, true))
        add(versions, text("GuiaVet Pro ${info.versionName}  •  build $code", 16, green, true), 8)
        add(versions, text("Use somente os APKs assinados do repositório oficial. O Android verifica a assinatura antes de instalar uma atualização.", 14, muted), 6)
        add(versions, button("Consultar novas versões", false) {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/celesti171/GuiaVet-Pro/actions"))) }
            catch (_: ActivityNotFoundException) { notice("Abra o endereço do projeto no navegador.") }
        }, 12)

        val security = card()
        add(security, text("Segurança", 20, ink, true))
        add(security, button("Alterar PIN", false) { changePinScreen() }, 10)
        add(security, button("Bloquear painel") { lock() }, 8)
    }

    private fun lock() { unlocked = false; unlockScreen() }

    private fun changePinScreen() {
        if (!unlocked) { unlockScreen(); return }
        page("Alterar PIN", back = { dashboard() })
        val c = card(top = 0)
        add(c, text("Defina um novo PIN", 21, ink, true))
        val current = pinField(c, "PIN atual")
        val replacement = pinField(c, "Novo PIN")
        val confirmation = pinField(c, "Confirmar novo PIN")
        add(c, button("Salvar novo PIN") {
            if (replacement.text.toString() != confirmation.text.toString()) {
                notice("Os PINs não coincidem."); return@button
            }
            try {
                when (pins.change(current.text.toString(), replacement.text.toString())) {
                    AdminPinStore.Check.VALID -> { notice("PIN alterado."); dashboard() }
                    AdminPinStore.Check.INVALID -> { current.text.clear(); notice("PIN atual incorreto.") }
                    AdminPinStore.Check.LOCKED -> { notice("Excesso de tentativas. Aguarde 30 segundos."); lock() }
                }
            } catch (e: Exception) { notice(e.message ?: "Não foi possível alterar o PIN.") }
        }, 14)
    }

    @Suppress("DEPRECATION")
    private fun pick(intent: Intent, requestCode: Int) {
        if (!unlocked) return
        pendingRequest = requestCode
        pickerStartedAt = SystemClock.elapsedRealtime()
        try { startActivityForResult(intent, requestCode) }
        catch (_: ActivityNotFoundException) {
            pendingRequest = 0; notice("Gerenciador de arquivos não encontrado.")
        }
    }

    @Deprecated("Compatibilidade com o seletor nativo Android 6+")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val allowed = unlocked && pendingRequest == requestCode &&
            SystemClock.elapsedRealtime() - pickerStartedAt <= PICKER_TIMEOUT
        pendingRequest = 0
        if (!allowed) { lock(); notice("Sessão expirada. Tente novamente."); return }
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            when (requestCode) {
                EXPORT -> {
                    val bytes = FullBackup.encode(db.list(DatabaseHelper.MEDICINE), db.list(DatabaseHelper.QUOTE))
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) }
                        ?: error("Não foi possível gravar o arquivo.")
                    notice("Backup completo exportado.")
                }
                RESTORE -> {
                    val bytes = contentResolver.openInputStream(uri)?.use { PhotoTools.readLimited(it, FullBackup.MAX_BYTES) }
                        ?: error("Não foi possível abrir o arquivo.")
                    val records = FullBackup.decode(bytes)
                    confirm("Restaurar ${records.count} registros?", "Registros com o mesmo ID serão preservados. O PIN não será alterado.") {
                        if (!unlocked) { lock(); return@confirm }
                        try {
                            val inserted = db.restoreFullBackup(records)
                            notice("$inserted registros restaurados; ${records.count - inserted} já existentes.")
                            dashboard()
                        } catch (e: Exception) { notice(e.message ?: "Não foi possível restaurar.") }
                    }
                }
            }
        } catch (e: Exception) { notice(e.message ?: "Falha no backup.") }
    }

    companion object {
        private const val EXPORT = 401
        private const val RESTORE = 402
        private const val PICKER_TIMEOUT = 180_000L
    }
}
