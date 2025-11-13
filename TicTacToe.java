import java.util.Scanner;

/*
Pseudo-code outline (required by lab):
- Declare class-level constants ROWS, COLS and board[][]
- main():
    - create Scanner
    - loop for full games:
        - clearBoard
        - set currentPlayer = "X", moveCount = 0
        - loop until game over:
            - display board
            - prompt for row(1-3) and col(1-3) using SafeInput.getRangedInt
            - convert to 0-based indices
            - while not isValidMove, re-prompt
            - place move, moveCount++
            - if moveCount >= 5 -> check isWin(currentPlayer)
            - if win -> announce and break
            - else if isTie() -> announce tie and break
            - else toggle player
        - ask to play again using SafeInput.getYNConfirm
- helper methods (private static):
    clearBoard, display, isValidMove, isWin, isRowWin, isColWin, isDiagonalWin, isTie, isAllWinVectorsBlocked
*/

public class TicTacToe {

    private static final int ROWS = 3;
    private static final int COLS = 3;
    private static String board[][] = new String[ROWS][COLS];

    public static void main(String[] args) {
        Scanner console = new Scanner(System.in);
        System.out.println("Welcome to Tic Tac Toe!");

        boolean playAgain = true;
        while (playAgain) {
            clearBoard();
            String currentPlayer = "X";
            int moveCount = 0;
            boolean gameOver = false;

            while (!gameOver) {
                display();
                // prompt for coordinates 1..3
                int row = SafeInput.getRangedInt(console, currentPlayer + " - Enter row (1-3): ", 1, 3) - 1;
                int col = SafeInput.getRangedInt(console, currentPlayer + " - Enter column (1-3): ", 1, 3) - 1;

                while (!isValidMove(row, col)) {
                    System.out.println("Invalid move — that space is already taken or out of range. Try again.");
                    display();
                    row = SafeInput.getRangedInt(console, currentPlayer + " - Enter row (1-3): ", 1, 3) - 1;
                    col = SafeInput.getRangedInt(console, currentPlayer + " - Enter column (1-3): ", 1, 3) - 1;
                }

                board[row][col] = currentPlayer;
                moveCount++;

                // Check for win or tie when possible
                if (moveCount >= 5 && isWin(currentPlayer)) {
                    display();
                    System.out.println("***** " + currentPlayer + " WINS! *****");
                    gameOver = true;
                } else if (isTie()) {
                    display();
                    System.out.println("***** It's a TIE! *****");
                    gameOver = true;
                } else {
                    currentPlayer = togglePlayer(currentPlayer);
                }
            } // end single game

            playAgain = SafeInput.getYNConfirm(console, "Play again? (Y/N): ");
        } // end playAgain loop

        System.out.println("Thanks for playing Tic Tac Toe!");
        console.close();
    }

    // ------- Helper methods -------

    private static void clearBoard() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                board[r][c] = " ";
            }
        }
    }

    private static void display() {
        System.out.println();
        System.out.println("    1   2   3");
        System.out.println("  -------------");
        for (int r = 0; r < ROWS; r++) {
            System.out.print((r + 1) + " |");
            for (int c = 0; c < COLS; c++) {
                System.out.print(" " + board[r][c] + " |");
            }
            System.out.println();
            System.out.println("  -------------");
        }
        System.out.println();
    }

    private static boolean isValidMove(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return false;
        return board[row][col].equals(" ");
    }

    private static boolean isWin(String player) {
        return isRowWin(player) || isColWin(player) || isDiagonalWin(player);
    }

    private static boolean isRowWin(String player) {
        for (int r = 0; r < ROWS; r++) {
            boolean all = true;
            for (int c = 0; c < COLS; c++) {
                if (!board[r][c].equals(player)) {
                    all = false;
                    break;
                }
            }
            if (all) return true;
        }
        return false;
    }

    private static boolean isColWin(String player) {
        for (int c = 0; c < COLS; c++) {
            boolean all = true;
            for (int r = 0; r < ROWS; r++) {
                if (!board[r][c].equals(player)) {
                    all = false;
                    break;
                }
            }
            if (all) return true;
        }
        return false;
    }

    private static boolean isDiagonalWin(String player) {
        // main diagonal
        boolean mainDiag = true;
        for (int i = 0; i < ROWS; i++) {
            if (!board[i][i].equals(player)) {
                mainDiag = false;
                break;
            }
        }
        if (mainDiag) return true;

        // anti-diagonal
        boolean antiDiag = true;
        for (int i = 0; i < ROWS; i++) {
            if (!board[i][ROWS - 1 - i].equals(player)) {
                antiDiag = false;
                break;
            }
        }
        return antiDiag;
    }

    /**
     * isTie:
     * - true if board is full and there is no winner
     * - OR true if all possible win vectors are blocked (no vector can produce a 3-in-a-row)
     */
    private static boolean isTie() {
        // if any empty space => not a tie by full-board criterion
        boolean anyEmpty = false;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c].equals(" ")) {
                    anyEmpty = true;
                    break;
                }
            }
            if (anyEmpty) break;
        }

        // If board full and no win -> tie
        if (!anyEmpty) {
            if (!isWin("X") && !isWin("O")) return true;
            else return false;
        }

        // Additional check: all win vectors blocked (no vector contains only X or only O)
        if (isAllWinVectorsBlocked()) return true;

        return false;
    }

    /**
     * Returns true if none of the 8 win vectors is still winnable by a single player
     * (i.e., every vector contains both X and O or is otherwise blocked).
     */
    private static boolean isAllWinVectorsBlocked() {
        // There are 8 vectors: 3 rows, 3 cols, 2 diagonals
        // For each vector gather symbols; if any vector contains only " " and one player's marks (no opponent), it's still winnable.
        // We'll say vector is blocked if it contains both X and O.
        // If every vector is blocked, return true.
        // Check rows
        for (int r = 0; r < ROWS; r++) {
            boolean hasX = false, hasO = false;
            for (int c = 0; c < COLS; c++) {
                if (board[r][c].equals("X")) hasX = true;
                if (board[r][c].equals("O")) hasO = true;
            }
            if (!(hasX && hasO)) {
                // there exists a row that is not blocked (could still be won by someone)
                return false;
            }
        }
        // Check cols
        for (int c = 0; c < COLS; c++) {
            boolean hasX = false, hasO = false;
            for (int r = 0; r < ROWS; r++) {
                if (board[r][c].equals("X")) hasX = true;
                if (board[r][c].equals("O")) hasO = true;
            }
            if (!(hasX && hasO)) {
                return false;
            }
        }
        // Check main diagonal
        boolean diagHasX = false, diagHasO = false;
        for (int i = 0; i < ROWS; i++) {
            if (board[i][i].equals("X")) diagHasX = true;
            if (board[i][i].equals("O")) diagHasO = true;
        }
        if (!(diagHasX && diagHasO)) return false;

        // Check anti-diagonal
        diagHasX = false; diagHasO = false;
        for (int i = 0; i < ROWS; i++) {
            if (board[i][ROWS - 1 - i].equals("X")) diagHasX = true;
            if (board[i][ROWS - 1 - i].equals("O")) diagHasO = true;
        }
        if (!(diagHasX && diagHasO)) return false;

        // If we reached here, all 8 vectors are blocked
        return true;
    }

    private static String togglePlayer(String current) {
        return current.equals("X") ? "O" : "X";
    }
}
