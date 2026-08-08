import {
  cpSync,
  mkdirSync,
  rmSync
} from 'node:fs';

rmSync('build', {
  recursive: true,
  force: true
});

mkdirSync('build', {
  recursive: true
});

// Copy static application files
cpSync('public', 'build', {
  recursive: true
});

// Copy only the Bootstrap files needed by the client
cpSync(
  'node_modules/bootstrap/dist',
  'build/vendor/bootstrap',
  { recursive: true }
);

// Copy Font Awesome CSS and fonts
cpSync(
  'node_modules/@fortawesome/fontawesome-free/css',
  'build/vendor/fontawesome/css',
  { recursive: true }
);

cpSync(
  'node_modules/@fortawesome/fontawesome-free/webfonts',
  'build/vendor/fontawesome/webfonts',
  { recursive: true }
);
