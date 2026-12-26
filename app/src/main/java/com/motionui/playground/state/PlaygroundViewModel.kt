package com.motionui.playground.state

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.model.BlockType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.LayoutWidth
import com.motionui.playground.model.PlaygroundAppState
import com.motionui.playground.model.PlaygroundBlock
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ShellDesign
import com.motionui.playground.model.TapAction
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import java.util.UUID

enum class StarterTemplate(val label: String) {
    MOBILE_CHAT("Mobile Chat"),
    DESKTOP_SETTINGS("GNOME Settings"),
    BLANK("Blank")
}

class PlaygroundViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("motion_ui_playground_v3", Context.MODE_PRIVATE)
    private val storageKey = "app_state_json"

    private val _state = MutableStateFlow(loadSavedOrDefault())
    val state: StateFlow<PlaygroundAppState> = _state.asStateFlow()

    private val _playMode = MutableStateFlow(false)
    val playMode: StateFlow<Boolean> = _playMode.asStateFlow()

    private val _selectedUid = MutableStateFlow<String?>(null)
    val selectedUid: StateFlow<String?> = _selectedUid.asStateFlow()

    private val _navHistory = MutableStateFlow<List<String>>(emptyList())
    val navHistory: StateFlow<List<String>> = _navHistory.asStateFlow()

    private val _activeTransitionOverride = MutableStateFlow<TransitionId?>(null)
    val activeTransitionOverride: StateFlow<TransitionId?> = _activeTransitionOverride.asStateFlow()

    private val _liveToast = MutableStateFlow<String?>(null)
    val liveToast: StateFlow<String?> = _liveToast.asStateFlow()

    private val _liveSheetTitle = MutableStateFlow<String?>(null)
    val liveSheetTitle: StateFlow<String?> = _liveSheetTitle.asStateFlow()

    private val _replayNonce = MutableStateFlow(0)
    val replayNonce: StateFlow<Int> = _replayNonce.asStateFlow()

    private fun loadSavedOrDefault(): PlaygroundAppState {
        val raw = prefs.getString(storageKey, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                val decoded = ExportGenerator.json.decodeFromString<PlaygroundAppState>(raw)
                if (decoded.screens.isNotEmpty()) return decoded
            }
        }
        return buildStarterState(StarterTemplate.MOBILE_CHAT)
    }

    private fun persist(next: PlaygroundAppState) {
        runCatching {
            prefs.edit().putString(storageKey, ExportGenerator.json.encodeToString(next)).apply()
        }
    }

    private fun mutateState(transform: (PlaygroundAppState) -> PlaygroundAppState) {
        _state.update { current ->
            val next = transform(current)
            persist(next)
            next
        }
    }

    fun setShell(shell: ShellDesign) = mutateState { it.copy(shell = shell) }

    fun setSpeed(speed: Float) = mutateState { it.copy(speedFactor = speed) }

    fun setScreenTransition(transition: TransitionId) {
        _activeTransitionOverride.value = null
        mutateState { it.copy(screenTransition = transition) }
    }

    fun togglePlayMode() {
        _playMode.update { !it }
        _liveSheetTitle.value = null
        _liveToast.value = null
        if (_playMode.value) {
            _selectedUid.value = null
        }
    }

    fun replayAnimations() {
        _replayNonce.update { it + 1 }
    }

    fun selectBlock(uid: String?) {
        _selectedUid.value = uid
    }

    fun selectScreen(index: Int) {
        _activeTransitionOverride.value = null
        mutateState { s ->
            val clamped = index.coerceIn(0, (s.screens.size - 1).coerceAtLeast(0))
            s.copy(activeScreenIndex = clamped)
        }
        _selectedUid.value = null
    }

    fun addScreen() {
        val id = "scr_${UUID.randomUUID().toString().take(8)}"
        mutateState { s ->
            val nextNum = s.screens.size + 1
            val newScreen = PlaygroundScreenModel(
                id = id,
                name = "Screen $nextNum",
                blocks = listOf(
                    PlaygroundBlock(
                        uid = newUid(),
                        type = BlockType.TOP_BAR,
                        label = "Screen $nextNum",
                        subtitle = "Tap in Play mode to go back",
                        visualId = LanguageId.MATERIAL_3E,
                        motionId = LanguageId.APPLE_HIG,
                        enterTransition = TransitionId.SLIDE_PUSH,
                        tapAction = TapAction(type = TapActionType.BACK)
                    )
                )
            )
            s.copy(
                screens = s.screens + newScreen,
                activeScreenIndex = s.screens.size
            )
        }
        _selectedUid.value = null
    }

    fun renameActiveScreen(name: String) = mutateState { s ->
        s.copy(
            screens = s.screens.mapIndexed { idx, scr ->
                if (idx == s.activeScreenIndex) scr.copy(name = name) else scr
            }
        )
    }

    fun deleteScreen(index: Int) = mutateState { s ->
        if (s.screens.size <= 1) return@mutateState s
        val remaining = s.screens.filterIndexed { i, _ -> i != index }
        s.copy(
            screens = remaining,
            activeScreenIndex = s.activeScreenIndex.coerceAtMost(remaining.lastIndex)
        )
    }

    fun loadStarter(template: StarterTemplate) {
        val currentShell = _state.value.shell
        val next = buildStarterState(template).copy(shell = currentShell)
        _state.value = next
        persist(next)
        _navHistory.value = emptyList()
        _liveToast.value = null
        _liveSheetTitle.value = null
        _selectedUid.value = null
        _replayNonce.update { it + 1 }
    }

    fun addBlock(type: BlockType, visual: LanguageId = LanguageId.MATERIAL_3E) {
        val created = PlaygroundBlock(
            uid = newUid(),
            type = type,
            label = type.defaultTitle,
            subtitle = type.defaultSubtitle,
            visualId = visual,
            motionId = if (visual == LanguageId.MATERIAL_3E) LanguageId.APPLE_HIG else null,
            enterTransition = TransitionId.FADE_SCALE
        )
        updateActiveBlocks { it + created }
        _selectedUid.value = created.uid
        _playMode.value = false
    }

    fun updateBlock(uid: String, transform: (PlaygroundBlock) -> PlaygroundBlock) {
        updateActiveBlocks { list ->
            list.map { if (it.uid == uid) transform(it) else it }
        }
    }

    fun moveBlock(fromIndex: Int, toIndex: Int) {
        updateActiveBlocks { list ->
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@updateActiveBlocks list
            }
            val mutable = list.toMutableList()
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            mutable
        }
    }

    fun duplicateBlock(uid: String) {
        updateActiveBlocks { list ->
            val idx = list.indexOfFirst { it.uid == uid }
            if (idx == -1) return@updateActiveBlocks list
            val copy = list[idx].copy(uid = newUid())
            list.toMutableList().apply { add(idx + 1, copy) }
        }
    }

    fun removeBlock(uid: String) {
        updateActiveBlocks { list -> list.filterNot { it.uid == uid } }
        if (_selectedUid.value == uid) _selectedUid.value = null
    }

    fun executeTapAction(block: PlaygroundBlock) {
        val act = block.tapAction ?: return
        val s = _state.value
        val activeScreen = s.screens.getOrNull(s.activeScreenIndex) ?: return
        when (act.type) {
            TapActionType.NAVIGATE -> {
                val targetIdx = s.screens.indexOfFirst { it.id == act.targetScreenId }
                if (targetIdx != -1 && targetIdx != s.activeScreenIndex) {
                    _activeTransitionOverride.value = act.transitionOverride
                    _navHistory.update { it + activeScreen.id }
                    mutateState { it.copy(activeScreenIndex = targetIdx) }
                }
            }
            TapActionType.BACK -> navigateBack(act.transitionOverride)
            TapActionType.TOAST -> {
                _liveToast.value = act.toastMessage?.takeIf { it.isNotBlank() } ?: block.label
            }
            TapActionType.SHEET -> {
                _liveSheetTitle.value = act.sheetTitle?.takeIf { it.isNotBlank() } ?: block.label
            }
            TapActionType.NONE -> Unit
        }
    }

    fun navigateBack(override: TransitionId? = null) {
        _activeTransitionOverride.value = override
        val history = _navHistory.value
        val s = _state.value
        if (history.isNotEmpty()) {
            val prevId = history.last()
            _navHistory.value = history.dropLast(1)
            val prevIdx = s.screens.indexOfFirst { it.id == prevId }
            if (prevIdx != -1) {
                mutateState { it.copy(activeScreenIndex = prevIdx) }
                return
            }
        }
        if (s.activeScreenIndex > 0) {
            mutateState { it.copy(activeScreenIndex = 0) }
        }
    }

    fun dismissToast() {
        _liveToast.value = null
    }

    fun dismissSheet() {
        _liveSheetTitle.value = null
    }

    fun showToast(message: String) {
        _liveToast.value = message
    }

    fun importJson(rawJson: String): Boolean {
        return runCatching {
            val parsed = ExportGenerator.json.decodeFromString<PlaygroundAppState>(rawJson)
            if (parsed.screens.isEmpty()) return false
            _state.value = parsed
            persist(parsed)
            _selectedUid.value = null
            _navHistory.value = emptyList()
            _replayNonce.update { it + 1 }
            true
        }.getOrDefault(false)
    }

    private fun updateActiveBlocks(transform: (List<PlaygroundBlock>) -> List<PlaygroundBlock>) {
        mutateState { s ->
            s.copy(
                screens = s.screens.mapIndexed { idx, scr ->
                    if (idx == s.activeScreenIndex) scr.copy(blocks = transform(scr.blocks)) else scr
                }
            )
        }
    }

    companion object {
        private fun newUid(): String = "blk_${UUID.randomUUID().toString().take(8)}"

        fun buildStarterState(template: StarterTemplate): PlaygroundAppState {
            return when (template) {
                StarterTemplate.MOBILE_CHAT -> PlaygroundAppState(
                    screenTransition = TransitionId.SLIDE_PUSH,
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "scr_inbox",
                            name = "Inbox",
                            blocks = listOf(
                                PlaygroundBlock(
                                    uid = "chat_1",
                                    type = BlockType.TOP_BAR,
                                    label = "TeleFluid",
                                    subtitle = "M3E Surface · Apple Spring",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.FADE_SCALE
                                ),
                                PlaygroundBlock(
                                    uid = "chat_2",
                                    type = BlockType.SEARCH_BAR,
                                    label = "Search chats & media…",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.FADE_SCALE,
                                    delayMs = 40
                                ),
                                PlaygroundBlock(
                                    uid = "chat_3",
                                    type = BlockType.SEGMENTED_TABS,
                                    label = "All / Unread / Channels",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.SLIDE_PUSH,
                                    delayMs = 80
                                ),
                                PlaygroundBlock(
                                    uid = "chat_4",
                                    type = BlockType.SWIPE_ROW,
                                    label = "Design Engineering",
                                    subtitle = "Drag right to archive",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.STAGGER_CASCADE,
                                    delayMs = 110
                                ),
                                PlaygroundBlock(
                                    uid = "chat_5",
                                    type = BlockType.HERO_CARD,
                                    label = "Alex · Release v2.4",
                                    subtitle = "Tap in Play mode -> Chat Thread",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.MATERIAL_3E,
                                    enterTransition = TransitionId.CONTAINER_MORPH,
                                    delayMs = 140,
                                    tapAction = TapAction(
                                        type = TapActionType.NAVIGATE,
                                        targetScreenId = "scr_thread",
                                        transitionOverride = TransitionId.SLIDE_PUSH
                                    )
                                ),
                                PlaygroundBlock(
                                    uid = "chat_6",
                                    type = BlockType.FAB,
                                    label = "New Chat",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.MATERIAL_3E,
                                    enterTransition = TransitionId.SHEET_RISE,
                                    delayMs = 180,
                                    tapAction = TapAction(
                                        type = TapActionType.SHEET,
                                        sheetTitle = "Start New Conversation"
                                    )
                                )
                            )
                        ),
                        PlaygroundScreenModel(
                            id = "scr_thread",
                            name = "Chat Thread",
                            blocks = listOf(
                                PlaygroundBlock(
                                    uid = "thr_1",
                                    type = BlockType.TOP_BAR,
                                    label = "← Chat Thread · Alex",
                                    subtitle = "Tap to return to Inbox",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.SLIDE_PUSH,
                                    tapAction = TapAction(
                                        type = TapActionType.BACK,
                                        transitionOverride = TransitionId.SLIDE_PUSH
                                    )
                                ),
                                PlaygroundBlock(
                                    uid = "thr_2",
                                    type = BlockType.TOGGLE_ROW,
                                    label = "120Hz Spring Bubbles",
                                    subtitle = "Velocity-preserving scroll",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.FADE_SCALE,
                                    delayMs = 50
                                ),
                                PlaygroundBlock(
                                    uid = "thr_3",
                                    type = BlockType.BOTTOM_SHEET,
                                    label = "Attachment Sheet",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.SHEET_RISE,
                                    delayMs = 90,
                                    layoutWidth = LayoutWidth.HALF,
                                    tapAction = TapAction(
                                        type = TapActionType.SHEET,
                                        sheetTitle = "Share Photo or File"
                                    )
                                ),
                                PlaygroundBlock(
                                    uid = "thr_4",
                                    type = BlockType.TOAST,
                                    label = "Send Ping",
                                    visualId = LanguageId.MATERIAL_3E,
                                    motionId = LanguageId.APPLE_HIG,
                                    enterTransition = TransitionId.FADE_SCALE,
                                    delayMs = 120,
                                    layoutWidth = LayoutWidth.HALF,
                                    tapAction = TapAction(
                                        type = TapActionType.TOAST,
                                        toastMessage = "Delivered with 120Hz spring!"
                                    )
                                )
                            )
                        )
                    )
                )

                StarterTemplate.DESKTOP_SETTINGS -> PlaygroundAppState(
                    screenTransition = TransitionId.FADE_SCALE,
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "scr_prefs",
                            name = "Preferences",
                            blocks = listOf(
                                PlaygroundBlock(
                                    uid = "gn_1",
                                    type = BlockType.TOP_BAR,
                                    label = "System Preferences",
                                    subtitle = "GNOME GTK4 / Libadwaita",
                                    visualId = LanguageId.GNOME_GTK,
                                    enterTransition = TransitionId.FADE_SCALE
                                ),
                                PlaygroundBlock(
                                    uid = "gn_2",
                                    type = BlockType.TOGGLE_ROW,
                                    label = "Zero-Bounce Popovers",
                                    subtitle = "Critically damped spring",
                                    visualId = LanguageId.GNOME_GTK,
                                    enterTransition = TransitionId.FADE_SCALE
                                ),
                                PlaygroundBlock(
                                    uid = "gn_3",
                                    type = BlockType.BUTTON_GROUP,
                                    label = "Keyboard Shortcuts",
                                    visualId = LanguageId.GNOME_GTK,
                                    enterTransition = TransitionId.SLIDE_PUSH,
                                    tapAction = TapAction(
                                        type = TapActionType.NAVIGATE,
                                        targetScreenId = "scr_keys",
                                        transitionOverride = TransitionId.SLIDE_PUSH
                                    )
                                )
                            )
                        ),
                        PlaygroundScreenModel(
                            id = "scr_keys",
                            name = "Shortcuts",
                            blocks = listOf(
                                PlaygroundBlock(
                                    uid = "gnk_1",
                                    type = BlockType.TOP_BAR,
                                    label = "← Keyboard Shortcuts",
                                    subtitle = "Tap to return",
                                    visualId = LanguageId.GNOME_GTK,
                                    enterTransition = TransitionId.SLIDE_PUSH,
                                    tapAction = TapAction(type = TapActionType.BACK)
                                ),
                                PlaygroundBlock(
                                    uid = "gnk_2",
                                    type = BlockType.ACCORDION,
                                    label = "Window Management",
                                    subtitle = "Super + Arrow snaps",
                                    visualId = LanguageId.GNOME_GTK,
                                    enterTransition = TransitionId.FADE_SCALE
                                )
                            )
                        )
                    )
                )

                StarterTemplate.BLANK -> PlaygroundAppState(
                    screens = listOf(
                        PlaygroundScreenModel(id = "scr_1", name = "Screen 1", blocks = emptyList())
                    )
                )
            }
        }
    }
}
