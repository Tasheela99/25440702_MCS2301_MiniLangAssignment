# Nested caller let binding changes free variable under dynamic scoping
# expect ast: (let multiplier 2 (fun compute n (* n multiplier) (fun use m (let multiplier 5 (call compute m)) (call use 4))))
# expect check: OK
# expect static: 8
# expect dynamic: 20
let multiplier = 2 in
let fun compute(n) = n * multiplier in
let fun use(m) =
    let multiplier = 5 in
    compute(m)
in
use(4)
