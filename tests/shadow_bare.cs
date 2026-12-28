character Person;
location Square;

scene ShadowTest at Square {
    Christ x: int = 7;
    if true {
        Christ x: int = x;
    }
    x = x + 1;
}
