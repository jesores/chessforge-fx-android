module io.github.jesores.chessforge.fx.android {
    requires javafx.controls;
    requires atlantafx.base;
    requires io.github.jesores.chessboard.fx.view;
    requires chesslib;
    requires org.apache.commons.lang3;
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;
    requires io.github.jesores.uci;

    exports io.github.jesores.chessforge.fx.android;
    exports io.github.jesores.chessforge.fx.android.domain;
    exports io.github.jesores.chessforge.fx.android.viewmodel;
    exports io.github.jesores.chessforge.fx.android.view;
}



