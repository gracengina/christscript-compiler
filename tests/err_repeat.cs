character C;
location L;

scene RepeatTest at L {
    repeat -1 {
    }
    repeat 0 {
        speak C, "This block is skipped.";
    }
}
