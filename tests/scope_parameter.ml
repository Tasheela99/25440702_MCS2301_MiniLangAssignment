let base = 2 in
let fun combine(n) = n + base in
let fun caller(base) = combine(base) in
caller(5)