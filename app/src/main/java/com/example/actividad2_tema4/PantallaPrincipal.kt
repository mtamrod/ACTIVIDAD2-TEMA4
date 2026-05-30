package com.example.actividad2_tema4

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(onMapaClick: () -> Unit, onSensoresClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tiendas de Cádiz") },
                actions = {
                    IconButton(onClick = onMapaClick) {
                        Icon(Icons.Filled.Map, contentDescription = "Ver mapa")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Button(
                    onClick = onSensoresClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Filled.Sensors, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sensores")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(tiendas) { tienda ->
                TiendaCard(tienda = tienda)
            }
        }
    }
}

@Composable
fun TiendaCard(tienda: Tienda) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var modoDetalle by remember { mutableStateOf(false) }

    // Animatable para swipe horizontal
    val offsetX = remember { Animatable(0f) }

    // updateTransition: anima elevación y borde al cambiar entre normal/detalle
    val transition = updateTransition(targetState = modoDetalle, label = "detalle")
    val elevacion by transition.animateDp(label = "elevation") { if (it) 16.dp else 4.dp }
    val bordeAncho by transition.animateDp(label = "borde") { if (it) 2.dp else 0.dp }
    val bordeColor by transition.animateColor(label = "bordeColor") { if (it) Color.Red else Color.Transparent }
    val paddingH by transition.animateDp(label = "paddingH") { if (it) 2.dp else 8.dp }

    // Animación infinita: escala suave solo si tiene oferta
    val infiniteTransition = rememberInfiniteTransition(label = "oferta")
    val escala by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = paddingH, vertical = 4.dp)
            .graphicsLayer {
                translationX = offsetX.value
                if (tienda.oferta) {
                    scaleX = escala
                    scaleY = escala
                }
            }
            .border(bordeAncho, bordeColor, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX.value > 100f -> {
                                    reproducirSonido(context, "caja_registradora")
                                    offsetX.animateTo(600f, tween(200))
                                    offsetX.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                                offsetX.value < -100f -> {
                                    reproducirSonido(context, "explosion")
                                    offsetX.animateTo(-600f, tween(200))
                                    offsetX.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                                else -> offsetX.animateTo(0f, spring())
                            }
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                    }
                )
            },
        elevation = CardDefaults.cardElevation(defaultElevation = elevacion),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Image(
                painter = painterResource(tienda.foto),
                contentDescription = tienda.nombre,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tienda.nombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (tienda.oferta) {
                        Surface(
                            color = Color.Red,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "OFERTA",
                                color = Color.White,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(tienda.calle, fontSize = 12.sp, color = Color.Gray)
                Text(tienda.productoPrincipal, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = { modoDetalle = !modoDetalle },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (modoDetalle) "Ver menos" else "Ver más")
                }
                // AnimatedVisibility para mostrar/ocultar descripción
                AnimatedVisibility(
                    visible = modoDetalle,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = tienda.descripcion,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }
    }
}

fun reproducirSonido(context: Context, nombre: String) {
    val id = context.resources.getIdentifier(nombre, "raw", context.packageName)
    if (id != 0) {
        val mp = MediaPlayer.create(context, id)
        mp?.setOnCompletionListener { it.release() }
        mp?.start()
    }
}
