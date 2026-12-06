/* Stepped pixel corners for .px elements (same maths as the CurseForge cards). The site is readable without it. */
(function () {
  var U = 3;
  function prof(R) { var a = []; for (var k = 0; k < R; k++) a.push(R - Math.round(Math.sqrt(R * R - (R - k - .5) * (R - k - .5)))); return a; }
  function poly(R) {
    if (R <= 0) return 'none';
    var x = prof(R), p = [], f = function (n) { return 'calc(100% - ' + n * U + 'px)'; }, k;
    for (k = R - 1; k >= 0; k--) p.push(x[k] * U + 'px ' + (k + 1) * U + 'px', x[k] * U + 'px ' + k * U + 'px');
    for (k = 0; k < R; k++) p.push(f(x[k]) + ' ' + k * U + 'px', f(x[k]) + ' ' + (k + 1) * U + 'px');
    for (k = R - 1; k >= 0; k--) p.push(f(x[k]) + ' ' + f(k + 1), f(x[k]) + ' ' + f(k));
    for (k = 0; k < R; k++) p.push(x[k] * U + 'px ' + f(k), x[k] * U + 'px ' + f(k + 1));
    return 'polygon(' + p.join(',') + ')';
  }
  var els = document.querySelectorAll('.px');
  for (var i = 0; i < els.length; i++) {
    var el = els[i], R = +(el.getAttribute('data-r') || 3), bw = parseFloat(getComputedStyle(el).getPropertyValue('--bw')) || 0;
    el.style.setProperty('--clip', poly(R));
    el.style.setProperty('--clip-in', poly(R - Math.round(bw / U)));
  }
})();
