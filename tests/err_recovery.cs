character Mary;
location Nazareth;

scene Check at Nazareth {
    if {
        speak Mary, "One.";
    }
    else {
        speak Mary, "Two.";
    }
    speak Mary, "Three.";
    else { }
    move Mary Nazareth;
}
