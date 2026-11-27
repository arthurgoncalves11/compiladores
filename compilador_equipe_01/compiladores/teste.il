.assembly extern mscorlib {}
.assembly _codigo_objeto{}
.module _codigo_objeto.exe

.class public _codigo_objeto{
.method static public void _principal(){
.entrypoint
.locals (int64 i_lado)
ldstr "digite um valor para lado: "
call void [mscorlib]System.Console::Write(string)
call string [mscorlib]System.Console::ReadLine()
call int64 [mscorlib]System.Int64::Parse(string)
stloc i_lado
ldstr "o valor digitado foi: "
call void [mscorlib]System.Console::Write(string)
ldloc i_lado
conv.r8
conv.i8
call void [mscorlib]System.Console::Write(int64)
ret
}
}