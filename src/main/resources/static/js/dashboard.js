(function () {
  // ---------- grafik ----------
  var canvas = document.getElementById('cBantuan');
  var rentang = document.getElementById('rentang');
  var kosong = document.getElementById('kosong');
  var chart = null;

  function fmt(d) {
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  }
  function label(s) {
    return new Date(s + 'T00:00:00').toLocaleDateString('id-ID', { day: 'numeric', month: 'short' });
  }

  function gambar(data) {
    var tren = data.tren || [];
    kosong.hidden = tren.length > 0;
    if (chart) chart.destroy();
    if (!tren.length) return;

    chart = new Chart(canvas, {
      type: 'line',
      data: {
        labels: tren.map(function (t) { return label(t.pekan); }),
        datasets: [
          { label: 'Bantuan disalurkan', data: tren.map(function (t) { return t.disetujui; }),
            borderColor: '#0d6efd', backgroundColor: '#0d6efd', borderWidth: 2.5, tension: .35, pointRadius: 3 },
          { label: 'Permintaan bantuan', data: tren.map(function (t) { return t.diminta; }),
            borderColor: '#6c757d', backgroundColor: '#6c757d', borderWidth: 1.8, tension: .35, pointRadius: 0 }
        ]
      },
      options: {
        responsive: true, maintainAspectRatio: false,
        interaction: { mode: 'index', intersect: false },
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { display: false }, ticks: { color: '#6c757d', font: { size: 11 } } },
          y: { beginAtZero: true, grid: { color: '#dee2e6' }, border: { display: false },
               ticks: { color: '#6c757d', font: { size: 11 } } }
        }
      }
    });
  }

  function muat() {
    var hari = parseInt(rentang.value, 10);
    var akhir = new Date();
    var awal = new Date();
    awal.setDate(awal.getDate() - hari);
    fetch(canvas.dataset.api + '?start=' + fmt(awal) + '&end=' + fmt(akhir), { headers: { Accept: 'application/json' } })
      .then(function (r) { return r.ok ? r.json() : Promise.reject(); })
      .then(gambar)
      .catch(function () { gambar({ tren: [] }); });
  }

  if (canvas && rentang && kosong) {
    rentang.addEventListener('change', muat);
    muat();
  }

  // ---------- peta sebaran ----------
  var PULAU = [
    [[95.3,5.6],[98,4],[100,2],[103.5,0],[106,-3],[106,-5.9],[104.5,-5.9],[102,-4],[100,-1.5],[98.5,1],[96,3.5]],
    [[105.2,-6.1],[108,-6.3],[111,-6.5],[114.5,-7.7],[114.4,-8.7],[111,-8.3],[108,-7.8],[105.5,-7]],
    [[108.9,1.5],[110,1.8],[112,1.5],[114,4.2],[117.5,6.8],[119,5],[118,2],[117.5,0.5],[116.5,-2.5],[115,-4],[112,-3.5],[110,-3],[109,-1]],
    [[119.8,0.8],[121,1.2],[124.8,1.6],[125,1],[123,0.5],[121,0.5],[120,-1]],
    [[119,-1],[120.5,-1.2],[121.5,-1],[123.2,-0.8],[122,-3],[121.2,-4.5],[120.5,-3],[119.5,-5.5],[119.4,-3.5],[118.8,-2.5]],
    [[121.5,-2.8],[123,-3.5],[123.5,-5],[122,-5.5],[121.5,-4]],
    [[131,-0.9],[134,-0.8],[137.5,-1.5],[141,-2.6],[141,-9],[138,-8.3],[135,-4.5],[133,-4],[132,-2.8],[131,-1.2]],
    [[114.5,-8.2],[119,-8.3],[119,-9],[114.5,-8.9]],
    [[119.8,-8.4],[125,-8.2],[127,-8.8],[124,-10.2],[120,-8.9]],
    [[127.5,1.5],[128.5,1.2],[128.3,-0.5],[127.8,-0.8]],
    [[128,-3],[130.5,-2.8],[130.5,-3.5],[128,-3.5]]
  ];

  // urutan penting: nama yang lebih spesifik di atas
  var KOORDINAT = [
    ['balikpapan',116.8,-1.2],['jawa barat',107.6,-6.9],['bandung',107.6,-6.9],['cianjur',107.1,-6.8],['garut',107.9,-7.2],
    ['bogor',106.8,-6.6],['sukabumi',106.9,-6.9],['bekasi',107.0,-6.2],['jakarta',106.8,-6.2],['banten',106.1,-6.4],
    ['lebak',106.2,-6.6],['tangerang',106.6,-6.2],['jawa tengah',110.2,-7.3],['semarang',110.4,-7.0],['demak',110.6,-6.9],
    ['pemalang',109.4,-6.9],['banyumas',109.2,-7.4],['purwokerto',109.2,-7.4],['cilacap',109.0,-7.7],['banjarnegara',109.7,-7.4],
    ['surakarta',110.8,-7.6],['solo',110.8,-7.6],['yogyakarta',110.4,-7.8],['jawa timur',112.7,-7.6],['surabaya',112.7,-7.3],
    ['malang',112.6,-8.0],['lumajang',113.2,-8.1],['jember',113.7,-8.2],['bali',115.2,-8.4],['lombok',116.3,-8.6],
    ['nusa tenggara barat',117.4,-8.6],['ntb',117.4,-8.6],['nusa tenggara timur',121.0,-9.0],['ntt',121.0,-9.0],
    ['aceh',96.7,4.7],['sumatera utara',99.0,2.0],['medan',98.7,3.6],['sumatera barat',100.4,-0.8],['padang',100.4,-0.9],
    ['riau',101.8,0.5],['jambi',103.6,-1.6],['sumatera selatan',104.0,-3.0],['palembang',104.8,-3.0],['bengkulu',102.3,-3.8],
    ['lampung',105.2,-4.9],['kalimantan barat',110.5,0.0],['pontianak',109.3,0.0],['kalimantan tengah',113.5,-1.7],
    ['kalimantan selatan',115.3,-3.0],['banjarmasin',114.6,-3.3],['kalimantan timur',116.5,0.5],['kalimantan utara',117.0,3.0],
    ['sulawesi utara',124.8,1.0],['manado',124.8,1.5],['gorontalo',122.4,0.6],['sulawesi tengah',120.2,-1.0],['palu',119.9,-0.9],
    ['sulawesi barat',119.3,-2.6],['sulawesi selatan',120.0,-3.7],['makassar',119.4,-5.1],['sulawesi tenggara',122.2,-4.0],
    ['maluku utara',127.8,0.8],['maluku',129.0,-3.3],['ambon',128.2,-3.7],['papua',138.0,-4.5]
  ];

  var peta = document.getElementById('peta');
  if (!peta) return;

  var NS = 'http://www.w3.org/2000/svg';
  var LON0 = 94, LON1 = 142, LAT0 = 7, LAT1 = -11.5;
  var W = 480, H = Math.round(W * (LAT0 - LAT1) / (LON1 - LON0));
  var sx = function (lon) { return (lon - LON0) / (LON1 - LON0) * W; };
  var sy = function (lat) { return (LAT0 - lat) / (LAT0 - LAT1) * H; };

  function dalam(x, y, poly) {
    var masuk = false;
    for (var i = 0, j = poly.length - 1; i < poly.length; j = i++) {
      var xi = poly[i][0], yi = poly[i][1], xj = poly[j][0], yj = poly[j][1];
      if ((yi > y) !== (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) masuk = !masuk;
    }
    return masuk;
  }
  function el(nama, atr) {
    var e = document.createElementNS(NS, nama);
    for (var k in atr) e.setAttribute(k, atr[k]);
    return e;
  }

  var svg = el('svg', { viewBox: '0 0 ' + W + ' ' + H, preserveAspectRatio: 'xMidYMid meet' });
  var STEP = 0.6;
  for (var lon = LON0; lon <= LON1; lon += STEP) {
    for (var lat = LAT0; lat >= LAT1; lat -= STEP) {
      for (var p = 0; p < PULAU.length; p++) {
        if (dalam(lon, lat, PULAU[p])) {
          svg.appendChild(el('circle', { cx: sx(lon).toFixed(1), cy: sy(lat).toFixed(1), r: 1.3, fill: '#ced4da' }));
          break;
        }
      }
    }
  }

  var titik = {};
  document.querySelectorAll('#sebaran-data li').forEach(function (li) {
    var nama = (li.dataset.lokasi || '').toLowerCase();
    var jumlah = parseInt(li.dataset.jumlah, 10) || 0;
    for (var i = 0; i < KOORDINAT.length; i++) {
      if (nama.indexOf(KOORDINAT[i][0]) !== -1) {
        var kunci = KOORDINAT[i][1] + ',' + KOORDINAT[i][2];
        titik[kunci] = titik[kunci] || { lon: KOORDINAT[i][1], lat: KOORDINAT[i][2], n: 0 };
        titik[kunci].n += jumlah;
        return;
      }
    }
  });

  Object.keys(titik).forEach(function (k) {
    var t = titik[k], x = sx(t.lon), y = sy(t.lat);
    svg.appendChild(el('circle', { cx: x, cy: y, r: 13, fill: '#0d6efd', 'fill-opacity': .15 }));
    svg.appendChild(el('circle', { cx: x, cy: y, r: 8, fill: '#0d6efd' }));
    var teks = el('text', { x: x, y: y + 3, 'text-anchor': 'middle', fill: '#fff', 'font-size': 8.5, 'font-weight': 600 });
    teks.textContent = t.n;
    svg.appendChild(teks);
  });

  peta.appendChild(svg);
})();
