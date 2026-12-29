character Mary;
location Nazareth;

scene Check at Nazareth {
    Christ helpers: int = 3;
    Christ jars: int = 6;
    Christ each: int = jars / helpers;   // divisor known only at run time
    repeat helpers - 1 {                 // count known only at run time
        speak Mary, "Fill a jar.";
    }
}
