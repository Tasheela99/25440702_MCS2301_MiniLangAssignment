# Caller parameter shadows a free variable
# expect ast: (let base 2 (fun combine n (+ n base) (fun caller base (call combine base) (call caller 5))))
# expect check: OK
# expect static: 7
# expect dynamic: 10
let base = 2 in
let fun combine(n) = n + base in
let fun caller(base) = combine(base) in
caller(5)
