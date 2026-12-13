// 界面图标只使用本地路径，动态内容沿用相同的线宽和尺寸。
const wumiIcon = (() => {
  const paths = {
    home:'M3 10 12 3l9 7v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z',
    friends:'M12 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0ZM2 20v-1a6 5 0 0 1 12 0v1M16 4a4 4 0 0 1 0 8m1 2q5 1 5 6',
    circle:'M15 12A6.5 6.5 0 1 1 2 12a6.5 6.5 0 1 1 13 0Zm7 0A6.5 6.5 0 1 1 9 12a6.5 6.5 0 1 1 13 0Z',
    lock:'M5 10h14q1 0 1 2v7q0 2-2 2H6q-2 0-2-2v-7q0-2 1-2Zm2 0V7a5 5 0 0 1 10 0v3m-5 5v2',
    date:'M5 5h14q2 0 2 2v12q0 2-2 2H5q-2 0-2-2V7q0-2 2-2Zm2-3v5m10-5v5M3 10h18M9 15l2 2 4-4',
    bookmark:'M5 5q0-2 2-2h10q2 0 2 2v16l-7-5-7 5z',
    star:'M12 2l3 6.5 7 1-5 5 1.2 7-6.2-3.4-6.2 3.4 1.2-7-5-5 7-1z',
    cat:'M3 15 4 4l5 3q3-1 6 0l5-3 1 11c0 8-18 8-18 0ZM8 12v1m8-1v1m-5 2 1 1 1-1',
    bell:'M5 10a7 7 0 1 1 14 0q0 5 2 7H3q2-2 2-7m5 10q2 2 4 0',
    grid:'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z',
    settings:'M9 5l1-3h4l1 3 2 1 3-.4 2 3.6-2 2v2l2 2-2 3.5-3-.6-2 1-1 3H10l-1-3-2-1-3 .6-2-3.5 2-2v-2l-2-2 2-3.6L7 6ZM15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0Z',
    heart:'M12 21 3.7 12A5.6 5.6 0 0 1 12 4.5 5.6 5.6 0 0 1 20.3 12Z',
    chat:'M21 11.5a9 8.5 0 0 1-12 8L3 21l1.5-5A9 8.5 0 1 1 21 11.5Z',
    pen:'M4 16 16 4q2-2 4 0t0 4L8 20l-5 1zM14 6l4 4',
    check:'M4 12l5 5 11-11',
    globe:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM2 12h20M12 2q-9 10 0 20 9-10 0-20Z',
    plus:'M12 5v14M5 12h14',
    arrow:'M4 12h16m-6-6 6 6-6 6',
    back:'M20 12H4m6 6-6-6 6-6',
    clock:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM12 6v6l4 2',
    smile:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0ZM8 10v.5M16 10v.5M8 15q4 4 8 0',
    list:'M9 5h12M9 12h12M9 19h12M3 5h1M3 12h1M3 19h1',
    audit:'M8 5H5v16h14V5h-3M8 3h8v4H8zM8 14l3 3 5-6',
    panel:'M5 4h14q2 0 2 2v12q0 2-2 2H5q-2 0-2-2V6q0-2 2-2Zm10 0v16',
    spark:'M10 4q1 8 8 9-7 1-8 9-1-8-8-9 7-1 8-9Zm9-2v6m-3-3h6',
    speaker:'M3 10l17-6v14L3 14zM6 15l2 6h4l-2-5',
    close:'M6 6l12 12M18 6 6 18',
    image:'M5 3h14q2 0 2 2v14q0 2-2 2H5q-2 0-2-2V5q0-2 2-2ZM3 17l5-5 4 4 4-5 5 6M10 8a1.5 1.5 0 1 1-3 0 1.5 1.5 0 1 1 3 0Z'
  };
  return name => '<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="'+paths[name]+'"/></svg>';
})();
document.querySelectorAll('[data-icon]').forEach(el => el.outerHTML = wumiIcon(el.dataset.icon));
