(module
(import "console" "log" (func $log (param i32 i32)))
(import "js" "mem" (memory 1))
(import "env" "console_log" (func $console_log_i32 (param i32)))
(import "env" "exit" (func $exit))
(data (i32.const 318)"Error en ejecucion: Se intentó dividir por cero.")
(data (i32.const 101)"Error en ejecucion: El resultado de una operacion sin signo dio negativo.")
(data (i32.const 177)"Error en ejecucion: El resultado de una suma de enteros genero overflow.")
(data (i32.const 252)"Error en ejecucion: se realizo una recursion sobre una funcion.")
(global $X:MAIN:FUNC1 (mut i32) (i32.const 0))
(global $B:MAIN (mut i32) (i32.const 0))
(global $A:MAIN (mut i32) (i32.const 0))
(global $Y:MAIN:FUNC1:FUNC2 (mut i32) (i32.const 0))
(global $funcionLlamadora (mut i32) (i32.const -1))
(global $funcionActual (mut i32) (i32.const -1))
(data (i32.const 400) "B")
(data (i32.const 403) "A")

(func $FUNC1:MAIN (param $X:MAIN:FUNC1 i32) (result i32)
	i32.const 2
	global.get $funcionLlamadora
	i32.eq
	(if
		(then
			i32.const 252
			i32.const 66
			call $log
			call $exit
			unreachable
		)
	)
	i32.const 0
	return
)


(func $FUNC2:MAIN:FUNC1 (param $Y:MAIN:FUNC1:FUNC2 i32) (result i32)
	i32.const 3
	global.get $funcionLlamadora
	i32.eq
	(if
		(then
			i32.const 252
			i32.const 66
			call $log
			call $exit
			unreachable
		)
	)
	global.get $A:MAIN
	global.set $X:MAIN:FUNC1
	i32.const 1
	global.set $Y:MAIN:FUNC1:FUNC2
	i32.const 0
	return
)



(func $main


	i32.const 10
	global.set $A:MAIN
	i32.const 5
	global.set $B:MAIN
	i32.const 403
	i32.const 3
	call $log
	global.get $A:MAIN
	call $console_log_i32
	i32.const 400
	i32.const 3
	call $log
	global.get $B:MAIN
	call $console_log_i32

)
	(export "main" (func $main))
)


