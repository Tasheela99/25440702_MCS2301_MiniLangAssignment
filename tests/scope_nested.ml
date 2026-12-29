let multiplier = 2 in
let fun compute(n) = n * multiplier in
let fun use(m) =
    let multiplier = 5 in
    compute(m)
in
use(4)