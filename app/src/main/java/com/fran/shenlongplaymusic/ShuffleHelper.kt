package com.fran.shenlongplaymusic

import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ShuffleOrder

/**
 * Orden aleatorio compartido (v2.6): se le da a ExoPlayer el MISMO orden
 * que usan los botones siguiente/anterior, para que al terminar una
 * canción suene la que el botón "siguiente" habría elegido.
 */
object ShuffleHelper {
    fun apply(player: ExoPlayer, order: IntArray) {
        if (order.isEmpty() || order.size != player.mediaItemCount) return
        try {
            player.setShuffleOrder(ShuffleOrder.DefaultShuffleOrder(order, System.nanoTime()))
        } catch (e: Exception) {
            // Si el reproductor no acepta el orden, queda el suyo propio.
        }
    }
}
