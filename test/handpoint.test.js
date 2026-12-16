'use strict';

// Tests of www/handpoint.js, the JavaScript API of the plugin. The file calls cordova.require when it loads, so each
// test sets a fake cordova on the global object first and loads a fresh copy of the file.

const test = require('node:test');
const assert = require('node:assert/strict');
const path = require('node:path');

const SOURCE = path.join(__dirname, '..', 'www', 'handpoint.js');

/**
 * Loads a fresh copy of the plugin. The fake native layer records each call and then runs `behaviour`.
 */
function loadPlugin(behaviour) {
  const calls = [];
  const nativeExec = (success, failure, service, action, args) => {
    calls.push({ success, failure, service, action, args });
    if (behaviour) {
      behaviour({ success, failure, service, action, args });
    }
  };
  global.cordova = { require: (name) => (name === 'cordova/exec' ? nativeExec : undefined) };
  delete require.cache[require.resolve(SOURCE)];
  return { plugin: require(SOURCE), calls };
}

test.afterEach(() => {
  delete global.cordova;
});

// Every method of the API. A removed or renamed method breaks the apps that call it, so this list is a contract.
// The first group takes (config, success, error). The second group takes (success, error) and sends an empty config.
const METHODS_WITH_CONFIG = [
  'setLocale', 'tokenizeCard', 'sale', 'refund', 'automaticRefund', 'saleReversal', 'refundReversal', 'motoSale',
  'motoRefund', 'motoReversal', 'preAuthorization', 'preAuthorizationReversal', 'preAuthorizationIncrease',
  'preAuthorizationCapture', 'motoPreauthorization', 'enableScanner', 'cancelRequest', 'stopCurrentTransaction',
  'tipAdjustment', 'signatureResult', 'connect', 'disconnect', 'setSharedSecret', 'setup', 'setParameter',
  'setLogLevel', 'update', 'listDevices', 'printReceipt', 'getTransactionsReport', 'getTransactionStatus',
  'setBrightness', 'enableLocation', 'disableBatteryOptimizations', 'isBatteryOptimizationOn', 'mposAuth',
  'updateWebView', 'setApn', 'enableNavigationBar', 'disableNavigationBar', 'reboot', 'blockUiBars', 'unblockUiBars',
  'enableVolumeKeys', 'disableVolumeKeys', 'hasWifiModule', 'hasPrinterModule', 'hasPhysicalKeyboardModule',
  'getPaxSerialNumber', 'getPaxModel', 'printDetailedLog', 'getSimInfo', 'hasSimReadPermission',
  'requestSimReadPermission', 'enableAutoStart', 'disableAutoStart', 'resumeTokenizedOperation',
  'resumeEnrichOperation', 'executeDependantOperation', 'finishDependantOperationWithoutCardOperation',
  'cancelDependantOperation', 'getDeviceLogs', 'getPendingTransaction',
];
const METHODS_WITHOUT_CONFIG = [
  'eventHandler', 'applicationDidGoBackground', 'getSDKVersion', 'getDeviceInfo', 'turnOffScreen', 'turnOnScreen',
  'turnOffScreenSaver', 'turnOnScreenSaver', 'cancelTokenizedOperation', 'finishTokenizedWithoutCardOperation',
  'startMonitoringConnections', 'stopMonitoringConnections',
];

test('the API has exactly the methods of the contract', () => {
  const { plugin } = loadPlugin();

  const actual = Object.getOwnPropertyNames(Object.getPrototypeOf(plugin))
    .filter((name) => name !== 'constructor' && name !== 'exec' && typeof plugin[name] === 'function')
    .sort();

  assert.deepEqual(actual, [...METHODS_WITH_CONFIG, ...METHODS_WITHOUT_CONFIG].sort());
});

for (const method of METHODS_WITH_CONFIG) {
  test(`${method} sends its own name and the config to the HandpointApiCordova service`, () => {
    const { plugin, calls } = loadPlugin();
    const config = { amount: '1000', currency: 978 };

    // setSharedSecret calls the success callback itself, so every call passes one.
    plugin[method](config, () => {}, () => {});

    assert.equal(calls.length, 1);
    assert.equal(calls[0].service, 'HandpointApiCordova');
    assert.equal(calls[0].action, method);
    assert.deepEqual(calls[0].args, [config]);
  });
}

for (const method of METHODS_WITHOUT_CONFIG) {
  test(`${method} sends its own name and an empty config to the HandpointApiCordova service`, () => {
    const { plugin, calls } = loadPlugin();

    plugin[method](() => {}, () => {});

    assert.equal(calls.length, 1);
    assert.equal(calls[0].service, 'HandpointApiCordova');
    assert.equal(calls[0].action, method);
    assert.deepEqual(calls[0].args, [{}]);
  });
}

test('exec wraps a config object in an array', () => {
  const { plugin, calls } = loadPlugin();

  plugin.exec('sale', { amount: '1' });

  assert.deepEqual(calls[0].args, [{ amount: '1' }]);
});

test('exec wraps a config array in a second array', () => {
  // Known defect: typeof [] is "object", so the branch that keeps an array as it is never runs.
  const { plugin, calls } = loadPlugin();

  plugin.exec('sale', ['a', 'b']);

  assert.deepEqual(calls[0].args, [['a', 'b']]);
});

test('exec sends an empty argument list for a config that is not an object or an array', () => {
  const { plugin, calls } = loadPlugin();

  plugin.exec('sale', 'text');
  plugin.exec('sale', undefined);
  plugin.exec('sale', 42);

  assert.deepEqual(calls.map((call) => call.args), [[], [], []]);
});

test('exec sends null in the argument list when the config is null', () => {
  // typeof null is "object", so the null config is wrapped. The native side gets a null argument.
  const { plugin, calls } = loadPlugin();

  plugin.exec('sale', null);

  assert.deepEqual(calls[0].args, [null]);
});

test('exec passes the result of the native layer to the success callback', () => {
  const { plugin } = loadPlugin(({ success }) => success('ref-1'));
  const results = [];

  plugin.sale({}, (result) => results.push(result), () => assert.fail('error callback'));

  assert.deepEqual(results, ['ref-1']);
});

test('exec passes the error of the native layer to the error callback', () => {
  const { plugin } = loadPlugin(({ failure }) => failure('Terminal is busy'));
  const errors = [];

  plugin.sale({}, () => assert.fail('success callback'), (error) => errors.push(error));

  assert.deepEqual(errors, ['Terminal is busy']);
});

test('exec calls the success callback for each event of a long-running call', () => {
  // The native side keeps the callback open for events, so one call gets many results.
  const { plugin } = loadPlugin(({ success }) => {
    success({ event: 'transactionStarted' });
    success({ event: 'endOfTransaction' });
  });
  const events = [];

  plugin.eventHandler((event) => events.push(event.event));

  assert.deepEqual(events, ['transactionStarted', 'endOfTransaction']);
});

test('exec does not fail when the native layer answers and the call has no callbacks', () => {
  const { plugin } = loadPlugin(({ success, failure }) => {
    success('ok');
    failure('error');
  });

  assert.doesNotThrow(() => plugin.sale({}));
});

test('exec passes an error that the native layer throws to the error callback', () => {
  const { plugin } = loadPlugin(() => {
    throw new Error('no bridge');
  });
  const errors = [];

  plugin.sale({}, () => {}, (error) => errors.push(error.message));

  assert.deepEqual(errors, ['no bridge']);
});

test('exec hides an error that the native layer throws when the call has no error callback', () => {
  const { plugin } = loadPlugin(() => {
    throw new Error('no bridge');
  });

  assert.doesNotThrow(() => plugin.sale({}));
});

test('exec throws when the success callback is not a function', () => {
  const { plugin, calls } = loadPlugin();

  assert.throws(() => plugin.sale({}, 'text'), {
    message: 'Handpoint.sale failure: successCallback is not a function',
  });
  assert.equal(calls.length, 0);
});

test('exec throws when the error callback is not a function', () => {
  const { plugin, calls } = loadPlugin();

  assert.throws(() => plugin.sale({}, () => {}, 'text'), {
    message: 'Handpoint.sale failure: errorCallback is not a function',
  });
  assert.equal(calls.length, 0);
});

test('exec checks the error callback before the success callback', () => {
  const { plugin } = loadPlugin();

  assert.throws(() => plugin.sale({}, 'text', 'text'), /errorCallback is not a function/);
});

test('setSharedSecret calls the success callback itself, also when the native call fails', () => {
  // Known behaviour: the success callback runs after the native call, whatever its result.
  const { plugin } = loadPlugin(({ failure }) => failure('Invalid secret'));
  const events = [];

  plugin.setSharedSecret({ sharedSecret: 'x' }, () => events.push('success'), (error) => events.push(error));

  assert.deepEqual(events, ['Invalid secret', 'success']);
});

test('setSharedSecret throws a TypeError when the call has no success callback', () => {
  // Known defect: the method calls successCallback without a check, after it sent the native call.
  const { plugin, calls } = loadPlugin();

  assert.throws(() => plugin.setSharedSecret({ sharedSecret: 'x' }), TypeError);
  assert.equal(calls.length, 1);
});

test('ConnectionMethod has the numbers that the native side reads as an index', () => {
  const { plugin } = loadPlugin();

  assert.deepEqual(plugin.ConnectionMethod, { BLUETOOTH: 0, USB: 1, ANDROID_PAYMENT: 2 });
});

test('Currency has the ISO 4217 numeric code of each currency', () => {
  const { plugin } = loadPlugin();

  assert.equal(plugin.Currency.EUR, 978);
  assert.equal(plugin.Currency.GBP, 826);
  assert.equal(plugin.Currency.USD, 840);
  for (const [code, value] of Object.entries(plugin.Currency)) {
    assert.match(code, /^[A-Z]{3}$/);
    assert.ok(Number.isInteger(value) && value > 0, `${code} has the value ${value}`);
  }
});

test('the module exports one shared instance', () => {
  const { plugin } = loadPlugin();

  assert.strictEqual(require(SOURCE), plugin);
});
