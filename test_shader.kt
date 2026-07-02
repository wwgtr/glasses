import android.graphics.RuntimeShader
fun main() {
    RuntimeShader("uniform float2 size; half4 main(float2 coord) { return half4(1.0); }")
}
