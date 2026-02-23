import React, {useEffect} from 'react';
import {SafeAreaView, Text, Button, Alert, NativeEventEmitter, NativeModules, Platform} from 'react-native';

const RNNativeBridge = NativeModules.RNNativeBridge || {};
const eventEmitter = new NativeEventEmitter(RNNativeBridge);

function quickHeuristic(body) {
  if (!body) return false;
  const lower = body.toLowerCase();
  if (/\b(verify|urgent|otp|one time password|click here|verify your|account suspended)\b/.test(lower)) return true;
  if (/https?:\/\//.test(lower)) return true;
  if (/\d{4,6}/.test(lower) && /otp|password|code/.test(lower)) return true;
  return false;
}

export default function App() {
  useEffect(() => {
    let smsSub, notifSub;
    try {
      smsSub = eventEmitter.addListener('onSmsReceived', (data) => {
        const from = data.from || 'unknown';
        const body = data.body || '';
        if (quickHeuristic(body)) {
          Alert.alert('Potential Scam SMS', `From: ${from}\n\n${body}`, [
            {text: 'Mark Safe', onPress: () => console.log('mark safe')},
            {text: 'Report', onPress: () => console.log('report')}
          ]);
        }
      });
    } catch (e) { console.warn('SMS event subscription failed', e); }

    try {
      notifSub = eventEmitter.addListener('onNotificationPosted', (data) => {
        const pkg = data.package || '';
        const title = data.title || '';
        const text = data.text || '';
        if (quickHeuristic(title + ' ' + text)) {
          Alert.alert('Suspicious Notification', `App: ${pkg}\n\n${title}\n\n${text}`, [
            {text: 'Dismiss'},
            {text: 'Report', onPress: () => console.log('report notif')}
          ]);
        }
      });
    } catch (e) { console.warn('Notification event subscription failed', e); }

    return () => {
      smsSub && smsSub.remove();
      notifSub && notifSub.remove();
    };
  }, []);

  return (
    <SafeAreaView style={{flex:1, alignItems:'center', justifyContent:'center', padding:16}}>
      <Text style={{fontSize:18, marginBottom:12}}>ScamShield — Android MVP</Text>
      <Text style={{textAlign:'center', marginBottom:16}}>
        This app listens for SMS and notifications on Android and shows alerts when suspicious content is detected.
      </Text>
      <Button title="Open Notification Settings" onPress={() => {
        if (Platform.OS === 'android') {
          // user must enable Notification Listener manually; deep link code can be added later
          Alert.alert('Action needed', 'Enable Notification Access for ScamShield in Settings → Apps → Special app access → Notification access');
        } else {
          Alert.alert('iOS note', 'iOS requires a Message Filter Extension for SMS filtering.');
        }
      }} />
    </SafeAreaView>
  );
}

