const paths: Record<string, string> = {
    dashboard: 'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
    projects: 'M3 7V5a2 2 0 0 1 2-2h5l2 3h7a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7z M3 9h18',
    calendar: 'M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z M7 3v4 M17 3v4 M3 10h18 M7 14h3 M14 14h3 M7 17h3',
    finance: 'M3 6h18v13H3z M3 9h18 M7 15h3 M17 13v4 M15 15h4',
    users: 'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M22 21v-2a4 4 0 0 0-3-4 M16 3a4 4 0 0 1 0 8',
    reports: 'M4 3v18h17 M8 17v-5 M13 17V7 M18 17V4',
    file: 'M6 3h8l5 5v13H6z M14 3v6h5 M9 13h7 M9 17h7',
    settings: 'M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8 M12 2v3 M12 19v3 M2 12h3 M19 12h3 M5 5l2 2 M17 17l2 2 M19 5l-2 2 M7 17l-2 2',
    user: 'M12 12a5 5 0 1 0 0-10 5 5 0 0 0 0 10 M3 22v-2a6 6 0 0 1 6-6h6a6 6 0 0 1 6 6v2',
    logout: 'M10 17l5-5-5-5 M15 12H3 M14 3h7v18h-7',
    menu: 'M4 6h16 M4 12h16 M4 18h16', plus: 'M12 5v14 M5 12h14', search: 'M10 17a7 7 0 1 0 0-14 7 7 0 0 0 0 14 M15 15l6 6',
    arrow: 'M9 18l6-6-6-6', back: 'M19 12H5 M11 6l-6 6 6 6', down: 'M6 9l6 6 6-6', close: 'M6 6l12 12 M18 6L6 18',
    download: 'M12 3v12 M7 10l5 5 5-5 M4 16v5h16v-5', upload: 'M12 16V4 M7 9l5-5 5 5 M4 16v5h16v-5',
    edit: 'M4 16L16 4l4 4L8 20H4z M14 6l4 4', trash: 'M3 6h18 M9 6V3h6v3 M6 6l1 15h10l1-15 M10 10v7 M14 10v7',
    check: 'M5 12l4 4L19 6', refresh: 'M20 7a9 9 0 1 0 1 9 M20 3v5h-5', heart: 'M12 21S3 15 3 8a5 5 0 0 1 9-3 5 5 0 0 1 9 3c0 7-9 13-9 13z',
    shield: 'M12 2l9 4v6c0 5-5 8-9 10-4-2-9-5-9-10V6z M8 12l3 3 5-6', clock: 'M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20 M12 6v6l4 2',
    info: 'M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20 M12 11v6 M12 7h.01', link: 'M10 13l4-4 M8 16l-2 2a4 4 0 0 1-6-6l5-5a4 4 0 0 1 6 0 M13 17a4 4 0 0 0 6 0l5-5a4 4 0 0 0-6-6l-2 2',
};
export default function Icon({ name, size = 19 }: {
    name: string;
    size?: number;
}) { return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name] || paths.file}/></svg>; }
