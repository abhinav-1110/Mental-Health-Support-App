package com.example.mentalhealthsupportapp.ui.home

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import android.widget.RadioGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Toast
import com.example.mentalhealthsupportapp.R

class BreathingFragment : Fragment() {

    private lateinit var tvBreathingCircle: TextView
    private lateinit var tvBreathingInstruction: TextView
    private lateinit var tvBreathingTimer: TextView
    private lateinit var btnStartBreathing: Button
    private lateinit var btnStopBreathing: Button
    private lateinit var rgBreathingDuration: RadioGroup
    private var sessionDurationSeconds = 60

    private val handler = Handler(Looper.getMainLooper())

    private var isBreathing = false
    private var elapsedSeconds = 0
    private var phaseIndex = 0
    private var lastAnimatedPhaseIndex = -1
    private lateinit var breathingRepository: BreathingRepository

    private var breathingAnimator: AnimatorSet? = null

    private val phases = listOf(
        "Inhale" to 4,
        "Hold" to 4,
        "Exhale" to 4
    )

    private val breathingRunnable = object : Runnable {
        override fun run() {

            if (!isBreathing) return
            if (elapsedSeconds >= sessionDurationSeconds) {
                completeBreathingSession()
                return
            }

            val phase = phases[phaseIndex]
            val phaseName = phase.first
            val phaseDuration = phase.second

            val secondsRemaining =
                phaseDuration - (elapsedSeconds % phaseDuration)

            tvBreathingCircle.text =
                "$phaseName\n$secondsRemaining"

            tvBreathingInstruction.text = when (phaseName) {
                "Inhale" -> "Breathe in slowly"
                "Hold" -> "Hold your breath gently"
                else -> "Breathe out slowly"
            }

            // Animate only when the breathing phase changes
            if (phaseIndex != lastAnimatedPhaseIndex) {

                when (phaseName) {
                    "Inhale" -> animateBreathingCircle(1.0f, 1.3f)

                    "Hold" -> {
                        tvBreathingCircle.scaleX = 1.3f
                        tvBreathingCircle.scaleY = 1.3f
                    }

                    "Exhale" -> animateBreathingCircle(1.3f, 1.0f)
                }

                lastAnimatedPhaseIndex = phaseIndex
            }

            tvBreathingTimer.text = String.format(
                "%02d:%02d",
                elapsedSeconds / 60,
                elapsedSeconds % 60
            )

            elapsedSeconds++

            if (elapsedSeconds % phaseDuration == 0) {
                phaseIndex = (phaseIndex + 1) % phases.size
            }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_breathing,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        breathingRepository = BreathingRepository(requireContext())

        tvBreathingCircle =
            view.findViewById(R.id.tvBreathingCircle)

        tvBreathingInstruction =
            view.findViewById(R.id.tvBreathingInstruction)

        tvBreathingTimer =
            view.findViewById(R.id.tvBreathingTimer)

        btnStartBreathing =
            view.findViewById(R.id.btnStartBreathing)

        btnStopBreathing =
            view.findViewById(R.id.btnStopBreathing)

        rgBreathingDuration =
            view.findViewById(R.id.rgBreathingDuration)
        val rvBreathingHistory =
            view.findViewById<RecyclerView>(R.id.rvBreathingHistory)

        rvBreathingHistory.layoutManager =
            LinearLayoutManager(requireContext())

        rvBreathingHistory.adapter =
            BreathingHistoryAdapter(breathingRepository.getSessions())

        btnStartBreathing.setOnClickListener {
            startBreathing()
        }

        btnStopBreathing.setOnClickListener {
            stopBreathing()
        }
        breathingRepository = BreathingRepository(requireContext())
    }

    private fun animateBreathingCircle(
        startScale: Float,
        endScale: Float
    ) {
        breathingAnimator?.cancel()

        val scaleX = ObjectAnimator.ofFloat(
            tvBreathingCircle,
            "scaleX",
            startScale,
            endScale
        )

        val scaleY = ObjectAnimator.ofFloat(
            tvBreathingCircle,
            "scaleY",
            startScale,
            endScale
        )

        breathingAnimator = AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            duration = 4000
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun startBreathing() {

        if (isBreathing) return
        sessionDurationSeconds = when (
            rgBreathingDuration.checkedRadioButtonId
        ) {
            R.id.rbThreeMinutes -> 180
            R.id.rbFiveMinutes -> 300
            else -> 60
        }

        for (i in 0 until rgBreathingDuration.childCount) {
            rgBreathingDuration.getChildAt(i).isEnabled = false
        }

        isBreathing = true
        elapsedSeconds = 0
        phaseIndex = 0
        lastAnimatedPhaseIndex = -1

        btnStartBreathing.isEnabled = false
        btnStopBreathing.isEnabled = true

        handler.removeCallbacks(breathingRunnable)
        handler.post(breathingRunnable)
    }

    private fun stopBreathing() {

        isBreathing = false

        handler.removeCallbacks(breathingRunnable)
        breathingAnimator?.cancel()

        tvBreathingCircle.scaleX = 1.0f
        tvBreathingCircle.scaleY = 1.0f

        btnStartBreathing.isEnabled = true
        btnStopBreathing.isEnabled = false

        tvBreathingCircle.text = "Ready?"

        tvBreathingInstruction.text =
            "Press start when you're ready"

        tvBreathingTimer.text = "00:00"
        for (i in 0 until rgBreathingDuration.childCount) {
            rgBreathingDuration.getChildAt(i).isEnabled = true
        }
    }
    private fun completeBreathingSession() {

        val completedDuration = sessionDurationSeconds / 60
        val completedCycles = sessionDurationSeconds / 12
        breathingRepository.saveSession(
            completedDuration,
            completedCycles
        )
        view?.findViewById<RecyclerView>(R.id.rvBreathingHistory)?.adapter =
            BreathingHistoryAdapter(breathingRepository.getSessions())

        stopBreathing()

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Session Completed! 🎉")
            .setMessage(
                "Great job taking time for yourself!\n\n" +
                        "Duration: $completedDuration minute(s)\n" +
                        "Completed cycles: $completedCycles\n\n" +
                        "Keep making time for your well-being."
            )
            .setPositiveButton("Done", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        isBreathing = false

        handler.removeCallbacks(breathingRunnable)
        breathingAnimator?.cancel()
        breathingAnimator = null
    }
}
