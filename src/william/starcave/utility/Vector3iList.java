package william.starcave.utility;

import java.util.Arrays;
import java.util.RandomAccess;

public class Vector3iList implements RandomAccess {
    private int[] x, y, z;
    private int size;

    public Vector3iList() {
        this.x = new int[]{};
        this.y = new int[]{};
        this.z = new int[]{};
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean contains(int x, int y, int z) {
        return indexOf(x, y, z) >= 0;
    }

    public boolean add(int x, int y, int z) {
        if (size + 1 > this.x.length) {
            ensureCapacity(size + 1);
        }

        this.x[size] = x;
        this.y[size] = y;
        this.z[size] = z;

        size++;

        return true;
    }

    public boolean remove(int x, int y, int z) {
        int idx = indexOf(x, y, z);
        if (idx >= 0) {
            remove(idx);
            return true;
        }
        return false;
    }

    public boolean containsAll(int[] x, int[] y, int[] z) {
        boolean doesContain = true;
        for (int idx = 0; idx < x.length; idx++) {
            doesContain &= contains(x[idx], y[idx], z[idx]);
        }
        return doesContain;
    }

    public boolean addAll(int[] x, int[] y, int[] z) {
        assert x.length == y.length && y.length == z.length;
        while (size + x.length > this.x.length) {
            ensureCapacity(size + x.length);
        }

        System.arraycopy(x, 0, this.x, size, x.length);
        System.arraycopy(y, 0, this.y, size, x.length);
        System.arraycopy(z, 0, this.z, size, x.length);
        size += x.length;

        return true;
    }

    public boolean removeAll(int[] x, int[] y, int[] z) {
        boolean removalResult = true;
        for (int idx = 0; idx < x.length; idx++) {
            removalResult &= remove(x[idx], y[idx], z[idx]);
        }
        return removalResult;
    }

    public void clear() {
        size = 0;
        Arrays.fill(x, 0);
        Arrays.fill(y, 0);
        Arrays.fill(z, 0);
    }

    public boolean equals(Object o) {
        if (!(o instanceof Vector3iList v)) return false;
        if (v.size != size) return false;
        for (int i = 0; i < size; i++) {
            if (v.x[i] != x[i] || v.y[i] != y[i] || v.z[i] != z[i]) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int i = 0; i < size; i++) {
            result = 31 * result + x[i];
            result = 31 * result + y[i];
            result = 31 * result + z[i];
        }
        return result;
    }

    public int[] get(int index, int[] dest) {
        if (index >= size || index < 0) throw new ArrayIndexOutOfBoundsException();

        dest[0] = x[index];
        dest[1] = y[index];
        dest[2] = z[index];

        return dest;
    }

    public int[] get(int index) {
        return get(index, new int[3]);
    }

    public void add(int index, int x, int y, int z) {
        if (index > size || index < 0) throw new ArrayIndexOutOfBoundsException();
        if (size + 1 > this.x.length) {
            ensureCapacity(size + 1);
        }

        System.arraycopy(this.x, index, this.x, index + 1, size - index);
        System.arraycopy(this.y, index, this.y, index + 1, size - index);
        System.arraycopy(this.z, index, this.z, index + 1, size - index);

        this.x[index] = x;
        this.y[index] = y;
        this.z[index] = z;

        size ++;
    }

    public int[] remove(int index, int[] dest) {
        if (index >= size || index < 0) throw new ArrayIndexOutOfBoundsException();
        dest[0] = x[index];
        dest[1] = y[index];
        dest[2] = z[index];

        int numToMove = size - index - 1;
        if (numToMove > 0) {
            System.arraycopy(x, index + 1, x, index, numToMove);
            System.arraycopy(y, index + 1, y, index, numToMove);
            System.arraycopy(z, index + 1, z, index, numToMove);
        }

        size--;
        return dest;
    }

    public int[] remove(int index) {
        return remove(index, new int[3]);
    }

    public int indexOf(int x, int y, int z) {
        for (int idx = 0; idx < size; idx++) {
            if (this.x[idx] == x && this.y[idx] == y && this.z[idx] == z) return idx;
        }
        return -1;
    }

    public int lastIndexOf(int x, int y, int z) {
        for (int idx = size - 1; idx >= 0; idx--) {
            if (this.x[idx] == x && this.y[idx] == y && this.z[idx] == z) return idx;
        }
        return -1;
    }

    public void set(int index, int x, int y, int z) {
        if (index >= size || index < 0) throw new ArrayIndexOutOfBoundsException();
        this.x[index] = x;
        this.y[index] = y;
        this.z[index] = z;
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > x.length) {
            int newCap = Math.max(minCapacity, x.length == 0 ? 1 : x.length << 1);
            x = Arrays.copyOf(x, newCap);
            y = Arrays.copyOf(y, newCap);
            z = Arrays.copyOf(z, newCap);
        }
    }
}
