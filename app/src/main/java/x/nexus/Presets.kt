package x.nexus
val CONTROLS = listOf("Saturação" to 100, "Contraste" to 100, "Brilho da imagem" to 100, "Temperatura" to 100,
  "Nitidez" to 100, "Vinheta" to 100, "Grão de filme" to 100, "Linhas CRT" to 100, "Aberração cromática" to 100)
// mesma ordem de CONTROLS
val PRESETS = linkedMapOf(
  "Natural" to intArrayOf(40,50,50,50,0,0,0,0,0),
  "Cinema" to intArrayOf(48,60,48,56,25,45,12,0,0),
  "Anime" to intArrayOf(65,57,52,48,45,0,0,0,0),
  "Gamer" to intArrayOf(60,62,52,46,60,15,0,0,6),
  "Ultra cor" to intArrayOf(82,56,50,50,20,0,0,0,0),
  "Noite" to intArrayOf(34,46,40,72,0,30,0,0,0),
  "Azul elétrico" to intArrayOf(55,56,50,22,25,20,0,0,10),
  "Vermelho cine" to intArrayOf(52,62,47,80,25,40,8,0,0),
  "CRT retrô" to intArrayOf(48,58,54,52,10,50,20,60,25),
  "Preto e branco" to intArrayOf(0,66,50,50,35,45,25,0,0))
