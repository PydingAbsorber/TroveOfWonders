package com.pyding.trove.shim.math;

public class Matrix4f {
    public final float[] m = new float[16];

    public Matrix4f() {
        identity();
    }

    public Matrix4f(Matrix4f other) {
        set(other);
    }

    public float m00() {
        return m[0];
    }

    public float m10() {
        return m[4];
    }

    public float m20() {
        return m[8];
    }

    public float m01() {
        return m[1];
    }

    public float m11() {
        return m[5];
    }

    public float m21() {
        return m[9];
    }

    public Matrix4f identity() {
        for (int i = 0; i < 16; i++) m[i] = i % 5 == 0 ? 1 : 0;
        return this;
    }

    public Matrix4f set(Matrix4f other) {
        System.arraycopy(other.m, 0, m, 0, 16);
        return this;
    }

    public Matrix4f mul(Matrix4f right) {
        float[] a = m.clone(), b = right.m.clone();
        for (int column = 0; column < 4; column++) {
            for (int row = 0; row < 4; row++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) sum += a[k * 4 + row] * b[column * 4 + k];
                m[column * 4 + row] = sum;
            }
        }
        return this;
    }

    public Matrix4f translation(float x, float y, float z) {
        return identity().translate(x, y, z);
    }

    public Matrix4f translate(float x, float y, float z) {
        for (int i = 0; i < 4; i++) m[12 + i] += m[i] * x + m[4 + i] * y + m[8 + i] * z;
        return this;
    }

    public Matrix4f scale(float x, float y, float z) {
        for (int i = 0; i < 4; i++) {
            m[i] *= x;
            m[4 + i] *= y;
            m[8 + i] *= z;
        }
        return this;
    }

    public Matrix4f scale(float s) {
        return scale(s, s, s);
    }

    private Matrix4f rotate(int a, int b, float angle) {
        float sin = (float) Math.sin(angle), cos = (float) Math.cos(angle);
        for (int i = 0; i < 4; i++) {
            float u = m[a + i], v = m[b + i];
            m[a + i] = u * cos + v * sin;
            m[b + i] = v * cos - u * sin;
        }
        return this;
    }

    public Matrix4f rotateX(float angle) {
        return rotate(4, 8, angle);
    }

    public Matrix4f rotateY(float angle) {
        return rotate(8, 0, angle);
    }

    public Matrix4f rotationY(float angle) {
        return identity().rotateY(angle);
    }

    public Matrix4f rotateZ(float angle) {
        return rotate(0, 4, angle);
    }

    public Matrix4f setPerspective(float fov, float aspect, float near, float far) {
        float h = (float) Math.tan(fov / 2);
        java.util.Arrays.fill(m, 0);
        m[0] = 1 / (h * aspect);
        m[5] = 1 / h;
        m[10] = (far + near) / (near - far);
        m[11] = -1;
        m[14] = 2 * far * near / (near - far);
        return this;
    }

    public Matrix4f lookAt(Vector3f eye, Vector3f center, Vector3f up) {
        Vector3f back = new Vector3f(eye).sub(center).normalize();
        Vector3f left = new Vector3f(up).cross(back).normalize();
        Vector3f top = new Vector3f(back).cross(left);
        Matrix4f look = new Matrix4f();
        Vector3f[] rows = {left, top, back};
        for (int i = 0; i < 3; i++) {
            look.m[i] = rows[i].x;
            look.m[4 + i] = rows[i].y;
            look.m[8 + i] = rows[i].z;
            look.m[12 + i] = -rows[i].dot(eye);
        }
        return mul(look);
    }

    public Matrix4f invert() {
        double[][] a = new double[4][8];
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) a[row][column] = m[column * 4 + row];
            a[row][4 + row] = 1;
        }
        for (int i = 0; i < 4; i++) {
            int pivot = i;
            for (int row = i + 1; row < 4; row++) if (Math.abs(a[row][i]) > Math.abs(a[pivot][i])) pivot = row;
            double[] swap = a[i];
            a[i] = a[pivot];
            a[pivot] = swap;
            double scale = a[i][i];
            for (int column = 0; column < 8; column++) a[i][column] /= scale;
            for (int row = 0; row < 4; row++) {
                double factor = a[row][i];
                if (row != i) for (int column = 0; column < 8; column++) a[row][column] -= factor * a[i][column];
            }
        }
        for (int row = 0; row < 4; row++) for (int column = 0; column < 4; column++) m[column * 4 + row] = (float) a[row][4 + column];
        return this;
    }

    public Vector3f transformDirection(float x, float y, float z, Vector3f out) {
        return out.set(m[0] * x + m[4] * y + m[8] * z, m[1] * x + m[5] * y + m[9] * z, m[2] * x + m[6] * y + m[10] * z);
    }

    public Vector3f transformPosition(float x, float y, float z, Vector3f out) {
        return transformDirection(x, y, z, out).add(m[12], m[13], m[14]);
    }

    public Vector3f transformPosition(Vector3f v, Vector3f out) {
        return transformPosition(v.x, v.y, v.z, out);
    }

    public Vector3f transformProject(Vector3f v) {
        float w = m[3] * v.x + m[7] * v.y + m[11] * v.z + m[15];
        return transformPosition(v.x, v.y, v.z, v).div(w);
    }
}
