character Jesus;
character Mary;
location Cana;

scene ScopeTest at Cana {
    Christ outer: int = 1;
    if outer > 0 {
        Christ inner: int = outer + 1;
        repeat inner {
            Christ deepest: bool = true;
        }
        outer = deepest;
    }
    outer = inner;
}
