package com.example.gomoku.game;

import com.example.game.game.Board;
import com.example.game.game.GameEngine;
import com.example.game.game.GameState;
import com.example.game.game.Player;
import com.example.game.game.UndoManager;
import com.example.game.game.WinChecker;

public class GameChecks {
    static void line(Board b, int r, int c, int dr, int dc, int n){
        for(int i=0;i<n;i++) b.place(r+i*dr,c+i*dc, Player.X);
    }
    static void win(GameEngine e){
        for(int i=0;i<4;i++){ e.makeMove(0,i); e.makeMove(1,i); }
        e.makeMove(0,4);
    }
    static void drawBoard(GameEngine e){
        int[][] cells=new int[2][50];
        int[] count=new int[2];
        for(int i=0;i<100;i++){
            int side=(i/10 + (i%10)/2)%2;
            cells[side][count[side]++]=i;
        }
        for(int i=0;i<100;i++){
            int cell=cells[i%2][i/2];
            if(!e.makeMove(cell/10,cell%10)) throw new AssertionError(i);
        }
    }
    // Первым ходит X
    public static void first(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(e.getCurrentPlayer()==Player.X)) throw new AssertionError("first");
    }
    // Новая доска пуста
    public static void empty(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(b.getOccupiedCount()==0 && b.isEmpty(0,0))) throw new AssertionError("empty");
    }
    // Нижний правый угол доступен
    public static void corner(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(e.makeMove(9,9))) throw new AssertionError("corner");
    }
    // Строка −1 отклонена
    public static void negative(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(!e.makeMove(-1,0))) throw new AssertionError("negative");
    }
    // Столбец 10 отклонён
    public static void outside(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(!e.makeMove(2,10))) throw new AssertionError("outside");
    }
    // Пустой игрок отклонён
    public static void nullPiece(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(!b.place(0,0,null))) throw new AssertionError("nullPiece");
    }
    // Занятая клетка отклонена
    public static void busy(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(e.makeMove(3,3) && !e.makeMove(3,3))) throw new AssertionError("busy");
    }
    // После ошибки очередь остаётся у O
    public static void turn(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(e.makeMove(3,3) && !e.makeMove(3,3) && e.getCurrentPlayer()==Player.O)) throw new AssertionError("turn");
    }
    // Два хода записаны в порядке X, O
    public static void history(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(e.makeMove(1,1) && e.makeMove(2,2) && e.getMoveHistory().get(0).getPlayer()==Player.X && e.getLastMove().getPlayer()==Player.O)) throw new AssertionError("history");
    }
    // Изменение копии не меняет оригинал
    public static void copy(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(b.place(1,2,Player.X) && b.copy().remove(1,2) && !b.isEmpty(1,2))) throw new AssertionError("copy");
    }
    // Повторное удаление отклонено
    public static void remove(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(b.place(0,1,Player.O) && b.remove(0,1) && !b.remove(0,1) && b.getOccupiedCount()==0)) throw new AssertionError("remove");
    }
    // После 100 установок поле заполнено
    public static void full(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        for(int i=0;i<100;i++) b.place(i/10,i%10,Player.X);
        if(!(b.isFull())) throw new AssertionError("full");
    }
    // Четырёх знаков недостаточно
    public static void four(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,0,0,0,1,4);
        if(!(!WinChecker.hasWon(b,0,2))) throw new AssertionError("four");
    }
    // Пять по горизонтали дают победу
    public static void horizontal(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,2,1,0,1,5);
        if(!(WinChecker.hasWon(b,2,3))) throw new AssertionError("horizontal");
    }
    // Пять по вертикали дают победу
    public static void vertical(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,0,9,1,0,5);
        if(!(WinChecker.hasWon(b,4,9))) throw new AssertionError("vertical");
    }
    // Главная диагональ распознана
    public static void diagonal(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,5,5,1,1,5);
        if(!(WinChecker.hasWon(b,9,9))) throw new AssertionError("diagonal");
    }
    // Обратная диагональ распознана
    public static void reverse(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,0,9,1,-1,5);
        if(!(WinChecker.hasWon(b,2,7))) throw new AssertionError("reverse");
    }
    // Разрыв линии исключает победу
    public static void gap(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,0,0,0,1,6); b.remove(0,3);
        if(!(!WinChecker.hasWon(b,0,1))) throw new AssertionError("gap");
    }
    // Шесть подряд дают линию длины 6
    public static void six(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        line(b,0,0,0,1,6);
        if(!(WinChecker.findWinningLine(b,0,2).size()==6)) throw new AssertionError("six");
    }
    // X выигрывает девятым ходом
    public static void winner(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        win(e);
        if(!(e.getState()== GameState.X_WON && e.getMoveCount()==9)) throw new AssertionError("winner");
    }
    // После победы новый ход отклонён
    public static void lock(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        win(e);
        if(!(!e.makeMove(8,8))) throw new AssertionError("lock");
    }
    // Отмена на пустом поле отклонена
    public static void undoEmpty(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();

        if(!(!e.undoLastMove())) throw new AssertionError("undoEmpty");
    }
    // Отмена пары возвращает очередь X
    public static void undoPair(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        e.makeMove(1,1); e.makeMove(2,2); new UndoManager(e).undoTwoMoves();
        if(!(e.getMoveCount()==0 && e.getCurrentPlayer()==Player.X && b.isEmpty(1,1) && b.isEmpty(2,2))) throw new AssertionError("undoPair");
    }
    // Сброс очищает результат и доску
    public static void reset(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        win(e); e.reset();
        if(!(!e.isGameOver() && e.getWinner()==null && e.getWinningLine().isEmpty() && b.getOccupiedCount()==0)) throw new AssertionError("reset");
    }
    // O выигрывает десятым ходом
    public static void oWins(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        for(int i=0;i<5;i++){e.makeMove(i*2,8); e.makeMove(1,i);}
        if(!(e.getState()==GameState.O_WON)) throw new AssertionError("oWins");
    }
    // 100 ходов без пяти подряд дают ничью
    public static void draw(){
        GameEngine e=new GameEngine();
        Board b=e.getBoard();
        drawBoard(e);
        if(!(e.getMoveCount()==100 && e.getState()==GameState.DRAW)) throw new AssertionError("draw");
    }
    public static void main(String[] args){
        first(); System.out.println("PASS 01 first");
        empty(); System.out.println("PASS 02 empty");
        corner(); System.out.println("PASS 03 corner");
        negative(); System.out.println("PASS 04 negative");
        outside(); System.out.println("PASS 05 outside");
        nullPiece(); System.out.println("PASS 06 nullPiece");
        busy(); System.out.println("PASS 07 busy");
        turn(); System.out.println("PASS 08 turn");
        history(); System.out.println("PASS 09 history");
        copy(); System.out.println("PASS 10 copy");
        remove(); System.out.println("PASS 11 remove");
        full(); System.out.println("PASS 12 full");
        four(); System.out.println("PASS 13 four");
        horizontal(); System.out.println("PASS 14 horizontal");
        vertical(); System.out.println("PASS 15 vertical");
        diagonal(); System.out.println("PASS 16 diagonal");
        reverse(); System.out.println("PASS 17 reverse");
        gap(); System.out.println("PASS 18 gap");
        six(); System.out.println("PASS 19 six");
        winner(); System.out.println("PASS 20 winner");
        lock(); System.out.println("PASS 21 lock");
        undoEmpty(); System.out.println("PASS 22 undoEmpty");
        undoPair(); System.out.println("PASS 23 undoPair");
        reset(); System.out.println("PASS 24 reset");
        oWins(); System.out.println("PASS 25 oWins");
        draw(); System.out.println("PASS 26 draw");
    }
}
