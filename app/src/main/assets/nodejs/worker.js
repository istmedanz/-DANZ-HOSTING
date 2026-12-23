'use strict';
const { parentPort, workerData } = require('worker_threads');
const path = require('path');
const Module = require('module');
const { name, dir, entry } = workerData;
// Use absolute __dirname-based paths in project code; process.chdir is not supported in worker threads.
process.env.NODE_ENV = process.env.NODE_ENV || 'production';
const original = console.log;
for (const level of ['log','info','warn','error']) {
  console[level] = (...args) => parentPort.postMessage('['+level.toUpperCase()+'] '+args.map(String).join(' '));
}
process.on('uncaughtException', e => parentPort.postMessage('[FATAL] '+(e.stack||e)));
process.on('unhandledRejection', e => parentPort.postMessage('[REJECTION] '+String(e)));
try {
  parentPort.postMessage('Loading '+entry);
  const m = new Module(entry, module);
  m.filename = entry;
  m.paths = Module._nodeModulePaths(dir);
  m.load(entry);
  parentPort.postMessage('Project module loaded');
} catch (e) {
  parentPort.postMessage('[START ERROR] '+(e.stack||e));
  throw e;
}
