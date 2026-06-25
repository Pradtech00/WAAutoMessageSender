package com.waautosender.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class WAAccessibilityService : AccessibilityService() {

    companion object {
        var instance: WAAccessibilityService? = null
            private set

        var isRunning = false
            private set

        private var shouldStop = false
        private var currentCount = 0
        private var targetCount = 0
        private var messageText = ""
        private var delayMs = 3000L
        private var statusCallback: ((Int, Int, Boolean) -> Unit)? = null

        fun startSending(
            message: String,
            count: Int,
            delay: Int,
            callback: (current: Int, total: Int, isDone: Boolean) -> Unit
        ) {
            messageText = message
            targetCount = count
            delayMs = delay * 1000L
            currentCount = 0
            shouldStop = false
            isRunning = true
            statusCallback = callback
        }

        fun stopSending() {
            shouldStop = true
            isRunning = false
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || shouldStop) return

        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event?.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            if (event.packageName?.toString() == "com.whatsapp") {
                handleWhatsAppEvent()
            }
        }
    }

    private fun handleWhatsAppEvent() {
        if (shouldStop || currentCount >= targetCount) {
            if (currentCount >= targetCount) {
                isRunning = false
                statusCallback?.invoke(currentCount, targetCount, true)
            }
            return
        }

        handler.postDelayed({
            if (shouldStop) return@postDelayed

            val rootNode = rootInActiveWindow ?: return@postDelayed
            val inputField = findInputField(rootNode)

            if (inputField != null) {
                inputField.performAction(AccessibilityNodeInfo.ACTION_FOCUS)

                val args = Bundle()
                args.putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    messageText
                )
                inputField.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

                handler.postDelayed({
                    if (shouldStop) return@postDelayed
                    val sendButton = findSendButton(rootInActiveWindow)
                    if (sendButton != null) {
                        sendButton.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        currentCount++
                        statusCallback?.invoke(currentCount, targetCount, false)

                        if (currentCount >= targetCount) {
                            isRunning = false
                            statusCallback?.invoke(currentCount, targetCount, true)
                        } else {
                            handler.postDelayed({
                                handleWhatsAppEvent()
                            }, delayMs)
                        }
                    }
                }, 500)
            }

            rootNode.recycle()
        }, 1000)
    }

    private fun findInputField(rootNode: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val editTexts = rootNode.findAccessibilityNodeInfosByViewId(
            "com.whatsapp:id/entry"
        )
        if (editTexts.isNotEmpty()) return editTexts[0]

        val conversationEntry = rootNode.findAccessibilityNodeInfosByViewId(
            "com.whatsapp:id/conversation_entry"
        )
        if (conversationEntry.isNotEmpty()) return conversationEntry[0]

        return findNodeByClassName(rootNode, "android.widget.EditText")
    }

    private fun findSendButton(rootNode: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (rootNode == null) return null

        val sendButtons = rootNode.findAccessibilityNodeInfosByViewId(
            "com.whatsapp:id/send"
        )
        if (sendButtons.isNotEmpty()) return sendButtons[0]

        // Manual search by content description or alternative ids recursively
        return findNodeByContentDescription(rootNode, "Send")
            ?: findNodeByContentDescription(rootNode, "Kirim")
    }

    private fun findNodeByContentDescription(
        node: AccessibilityNodeInfo,
        contentDescription: String
    ): AccessibilityNodeInfo? {
        if (node.contentDescription?.toString().equals(contentDescription, ignoreCase = true)) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findNodeByContentDescription(child, contentDescription)
            if (result != null) return result
        }
        return null
    }

    private fun findNodeByClassName(
        node: AccessibilityNodeInfo,
        className: String
    ): AccessibilityNodeInfo? {
        if (node.className?.toString() == className) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findNodeByClassName(child, className)
            if (result != null) return result
        }
        return null
    }

    override fun onInterrupt() {
        isRunning = false
        instance = null
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        instance = null
    }
}
