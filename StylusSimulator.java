import java.io.*;
import java.util.*;

public class StylusSimulator {

    static class Rectangle {
        int x, y, w, h;

        Rectangle(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        boolean equalsRect(int x, int y, int w, int h) {
            return this.x == x && this.y == y && this.w == w && this.h == h;
        }

        // Check if overlaps or even touches (invalid case)
        boolean overlapsOrTouches(Rectangle other) {
            return !(this.x + this.w <= other.x ||
                     other.x + other.w <= this.x ||
                     this.y + this.h <= other.y ||
                     other.y + other.h <= this.y);
        }

        // Check if fully enclosed by another
        boolean isEnclosedBy(Rectangle other) {
            return this.x > other.x &&
                   this.y > other.y &&
                   this.x + this.w < other.x + other.w &&
                   this.y + this.h < other.y + other.h;
        }
    }

    static int width, height;
    static List<Rectangle> rectangles = new ArrayList<>();
    static List<String> invalidCommands = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        height = Integer.parseInt(st.nextToken()); // M = height
        width = Integer.parseInt(st.nextToken());  // N = width

        int C = Integer.parseInt(br.readLine().trim());

        for (int i = 0; i < C; i++) {
            String command = br.readLine().trim();
            if (!processCommand(command)) {
                invalidCommands.add(command);
            }
        }

        // Print invalid commands
        for (String cmd : invalidCommands) {
            System.out.println(cmd);
        }

        // Print number of remaining valid rectangles
        System.out.println(rectangles.size());
    }

    // --------------------------------------------
    //  Process Each Command
    // --------------------------------------------
    static boolean processCommand(String command) {
        String[] parts = command.split(" ");
        String cmd = parts[0];
        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);
        int w = Integer.parseInt(parts[3]);
        int h = Integer.parseInt(parts[4]);

        switch (cmd) {
            case "draw": return handleDraw(x, y, w, h);
            case "remove": return handleRemove(x, y, w, h);
            case "extend": return handleExtend(x, y, w, h);
            case "shrink": return handleShrink(x, y, w, h);
            default: return false;
        }
    }

    // --------------------------------------------
    //  Command Handlers
    // --------------------------------------------

    static boolean handleDraw(int x, int y, int w, int h) {
        if (!isWithinBounds(x, y, w, h)) return false;
        Rectangle newRect = new Rectangle(x, y, w, h);

        for (Rectangle r : rectangles) {
            if (newRect.overlapsOrTouches(r) || newRect.isEnclosedBy(r) || r.isEnclosedBy(newRect))
                return false;
        }

        rectangles.add(newRect);
        return true;
    }

    static boolean handleRemove(int x, int y, int w, int h) {
        Iterator<Rectangle> it = rectangles.iterator();
        while (it.hasNext()) {
            Rectangle r = it.next();
            if (r.equalsRect(x, y, w, h)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    static boolean handleExtend(int x, int y, int w, int h) {
        Rectangle target = findByTopLeft(x, y);
        if (target == null) return false;

        // Must extend (equal or larger ok)
        if (w < target.w || h < target.h) return false;

        // Check bounds
        if (!isWithinBounds(x, y, w, h)) return false;

        Rectangle extended = new Rectangle(x, y, w, h);

        // Check against others
        for (Rectangle r : rectangles) {
            if (r != target && (extended.overlapsOrTouches(r) || extended.isEnclosedBy(r) || r.isEnclosedBy(extended)))
                return false;
        }

        // Update dimensions
        target.w = w;
        target.h = h;
        return true;
    }

    static boolean handleShrink(int x, int y, int w, int h) {
        Rectangle target = findByTopLeft(x, y);
        if (target == null) return false;

        // Must shrink (equal or smaller ok)
        if (w > target.w || h > target.h) return false;

        // Check if already smaller than requested (invalid)
        if (w < target.w || h < target.h) {
            // Shrink allowed
            target.w = w;
            target.h = h;
            return true;
        }

        // If already at same size, valid
        return true;
    }

    // --------------------------------------------
    //  Utility Methods
    // --------------------------------------------

    static Rectangle findByTopLeft(int x, int y) {
        for (Rectangle r : rectangles) {
            if (r.x == x && r.y == y) return r;
        }
        return null;
    }

    static boolean isWithinBounds(int x, int y, int w, int h) {
        return x >= 0 && y >= 0 && x + w <= width && y + h <= height;
    }
}
