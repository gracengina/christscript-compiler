character C;
location L;

scene OverflowTest at L {
    Christ overflow: int = 2147483647 + 1;
    Christ minDivide: int = -2147483648 / -1;
}
