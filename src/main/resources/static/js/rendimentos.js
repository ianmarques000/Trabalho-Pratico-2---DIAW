(function () {
  var box = document.getElementById('rendimentos');
  var add = document.getElementById('add-rendimento');
  var msg = document.getElementById('msg-limite');
  if (!box || !add) return;
  var max = Number(box.dataset.max);

  function reindexar() {
    var linhas = box.querySelectorAll('.linha-rendimento');
    linhas.forEach(function (linha, i) {
      var inputs = linha.querySelectorAll('input');
      inputs[0].name = 'rendimentos[' + i + '].entidadeEmpregadora';
      inputs[1].name = 'rendimentos[' + i + '].valor';
    });
    var cheio = linhas.length >= max;
    add.hidden = cheio;
    msg.hidden = !cheio;
  }

  add.addEventListener('click', function () {
    if (box.children.length >= max) return;
    var div = document.createElement('div');
    div.className = 'linha-rendimento';
    div.innerHTML =
      '<input placeholder="Entidade empregadora">' +
      '<input placeholder="Rendimento (R$)" inputmode="decimal">' +
      '<button type="button" class="link remover">Remover</button>';
    box.appendChild(div);
    reindexar();
  });

  box.addEventListener('click', function (e) {
    if (e.target.classList.contains('remover')) {
      e.target.closest('.linha-rendimento').remove();
      reindexar();
    }
  });

  reindexar();
})();
