import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';

class PushNotificationService {
  Future<String?> initialize() async {
    try {
      await Firebase.initializeApp();
      await FirebaseMessaging.instance
          .requestPermission(alert: true, badge: true, sound: true);
      final token = await FirebaseMessaging.instance.getToken();
      FirebaseMessaging.onMessage.listen((message) {});
      return token;
    } catch (_) {
      return null;
    }
  }
}
