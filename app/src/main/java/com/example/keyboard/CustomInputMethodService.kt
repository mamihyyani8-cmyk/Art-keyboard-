package com.example.keyboard

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.AppDatabase
import com.example.data.KeyboardPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

enum class KeyboardFieldType {
    TEXT,
    EMAIL,
    URI,
    NUMBER,
    PHONE,
    NUMBER_PIN
}

class CustomInputMethodService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var preferences: KeyboardPreferences
    private lateinit var vibrator: Vibrator
    private lateinit var audioManager: AudioManager

    private val currentFieldTypeState = mutableStateOf(KeyboardFieldType.TEXT)
    private val currentActionLabelState = mutableStateOf("Enter")
    private val currentActionIdState = mutableStateOf(0)
    private val currentSurroundingTextState = mutableStateOf("")

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferences = KeyboardPreferences(this)
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    override fun onCreateInputView(): View {
        val composeView = ComposeView(this)
        composeView.setViewTreeLifecycleOwner(this)
        composeView.setViewTreeViewModelStoreOwner(this)
        composeView.setViewTreeSavedStateRegistryOwner(this)

        val snippetDao = AppDatabase.getDatabase(this).snippetDao()
        val snippetsFlow = snippetDao.getAllSnippets()

        composeView.setContent {
            val snippets by snippetsFlow.collectAsState(initial = emptyList())

            KeyboardLayoutView(
                preferences = preferences,
                fieldType = currentFieldTypeState.value,
                actionLabel = currentActionLabelState.value,
                actionId = currentActionIdState.value,
                surroundingText = currentSurroundingTextState.value,
                onKeyTyped = { text ->
                    commitText(text)
                    updateSurroundingText()
                },
                onReplaceCurrentWord = { word ->
                    replaceCurrentWord(word)
                    updateSurroundingText()
                },
                onDelete = {
                    deleteChar()
                    updateSurroundingText()
                },
                onSpace = {
                    commitText(" ")
                    updateSurroundingText()
                },
                onEnter = {
                    performEnterAction()
                },
                onSwitchIme = {
                    switchIme()
                },
                onCloseKeyboard = {
                    requestHideSelf(0)
                },
                onFeedback = {
                    triggerFeedback()
                },
                snippetsList = snippets
            )
        }
        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        currentFieldTypeState.value = detectFieldType(info)
        currentActionLabelState.value = getActionLabel(info)
        currentActionIdState.value = info?.actionId ?: 0
        updateSurroundingText()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
    }

    private fun updateSurroundingText() {
        val ic: InputConnection = currentInputConnection ?: return
        val textBefore = ic.getTextBeforeCursor(50, 0)?.toString() ?: ""
        currentSurroundingTextState.value = textBefore
    }

    private fun commitText(text: String) {
        val ic: InputConnection = currentInputConnection ?: return
        ic.commitText(text, 1)
    }

    private fun replaceCurrentWord(newWord: String) {
        val ic: InputConnection = currentInputConnection ?: return
        val textBefore = ic.getTextBeforeCursor(40, 0)?.toString() ?: ""
        val lastWord = textBefore.substringAfterLast(' ', "").substringAfterLast('\n', "")

        if (lastWord.isNotEmpty() && !textBefore.endsWith(" ")) {
            ic.deleteSurroundingText(lastWord.length, 0)
        }
        ic.commitText("$newWord ", 1)
    }

    private fun deleteChar() {
        val ic: InputConnection = currentInputConnection ?: return
        val selectedText = ic.getSelectedText(0)
        if (selectedText.isNullOrEmpty()) {
            ic.deleteSurroundingText(1, 0)
        } else {
            ic.commitText("", 1)
        }
    }

    private fun performEnterAction() {
        val ic: InputConnection = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val imeAction = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE

        if (imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(imeAction)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun switchIme() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val switched = switchToNextInputMethod(false)
            if (!switched) {
                imm?.showInputMethodPicker()
            }
        } else {
            imm?.showInputMethodPicker()
        }
    }

    private fun triggerFeedback() {
        if (preferences.vibrationEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(20)
                }
            } catch (e: Exception) {
                // Ignore vibration failure
            }
        }
        if (preferences.soundEnabled) {
            try {
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 1.0f)
            } catch (e: Exception) {
                // Ignore sound failure
            }
        }
    }

    private fun detectFieldType(info: EditorInfo?): KeyboardFieldType {
        if (info == null) return KeyboardFieldType.TEXT
        val inputType = info.inputType
        val classType = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        return when {
            classType == InputType.TYPE_CLASS_PHONE -> KeyboardFieldType.PHONE
            classType == InputType.TYPE_CLASS_NUMBER && (variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) -> KeyboardFieldType.NUMBER_PIN
            classType == InputType.TYPE_CLASS_NUMBER -> KeyboardFieldType.NUMBER
            variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> KeyboardFieldType.EMAIL
            variation == InputType.TYPE_TEXT_VARIATION_URI -> KeyboardFieldType.URI
            else -> KeyboardFieldType.TEXT
        }
    }

    private fun getActionLabel(info: EditorInfo?): String {
        if (info == null) return "Enter"
        val action = info.imeOptions and EditorInfo.IME_MASK_ACTION
        return when (action) {
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "Enter"
        }
    }
}
