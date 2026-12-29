character Mary;
location Nazareth;

scene Check at Nazareth {
    Christ n: int = 1;
    if n > 0 {
        speak Mary, "Yes.";
    } else if n < 0 {
        speak Mary, "No.";
    }
}
