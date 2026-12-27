character Jesus;
location Cana;

scene WaterToWine at Cana {
    Christ jars: int = 6;
    speak Jesus, "Fill the jars.";

    if (jars > 0) {
        // Shadowing: reads outer 'jars' (6), creates a new inner 'jars' (12)
        Christ jars: int = jars + 6;
        Christ filled: bool = true;
    }

    // Back in outer scope: 'jars' is still valid and equals 6
    jars = jars - 1;
}