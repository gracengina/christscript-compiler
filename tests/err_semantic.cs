character Mary;
location Nazareth;
scene Mary at Nowhere {            // duplicate global + undeclared location
    Christ x: int = "hello";       // type mismatch
    Christ y: int = 10 / 0;        // compile-time division by zero
    speak Unknown, 123;            // undeclared character + non-text message
    repeat -3 { }                  // negative repeat literal
}