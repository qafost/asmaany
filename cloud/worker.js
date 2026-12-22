/**
 * عامل «أسمعني» السحابي — بيخزّن مكتبة صاحب التطبيق على Cloudflare R2.
 *
 * الخطوات اللي بتتعمل مرة واحدة من لوحة Cloudflare:
 * 1) R2 → Create bucket باسم `asmaany` — ومن غير ما تشغّل Public access.
 * 2) Workers → Create → الصق الكود ده كله → Deploy.
 *    وبعدين في إعدادات الـ Worker:
 *      • Binding من نوع R2 bucket باسم `BUCKET` مربوط بالبكت `asmaany`.
 *      • Secret اسمه `APP_KEY` بقيمة كود سري طويل تختاره بنفسك.
 * 3) ابعت رابط الـ Worker (شكله https://asmaany.<اسمك>.workers.dev)
 *    ونفس الكود السري — بيتحطوا في التطبيق في: الإعدادات ← السحابة.
 *
 * كل الطلبات لازم يكون معاها هيدر x-app-key = نفس الكود السري،
 * والبكت نفسه خاص: مفيش روابط عامة ولا مشاركة.
 */

const KEY_HEADER = "x-app-key";

const json = (data, status = 200) =>
  new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json; charset=utf-8" },
  });

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    // فحص صحة بسيط من غير كود سري — بيرجّع بس إن العامل شغال.
    if (url.pathname === "/health") {
      return json({ ok: true, name: "asmaany", version: 1 });
    }

    // البوابة: مفيش طلب بيعدي من غير الكود السري.
    if (request.headers.get(KEY_HEADER) !== env.APP_KEY) {
      return json({ error: "unauthorized" }, 401);
    }

    const key = url.searchParams.get("key") || "";
    if (!key && url.pathname !== "/") {
      return json({ error: "missing key" }, 400);
    }

    switch (url.pathname) {
      // رفع ملف: التطبيق بيبعت الملف كـ stream، والـ Worker بيحطه في R2.
      case "/upload": {
        if (request.method !== "POST" && request.method !== "PUT") {
          return json({ error: "method not allowed" }, 405);
        }
        const length = Number(request.headers.get("content-length") || "0");
        if (!length) return json({ error: "content-length required" }, 411);

        const type = request.headers.get("content-type") || "application/octet-stream";
        // R2 محتاج طول معروف للستريم، فبنلفّه في FixedLengthStream.
        const { readable, writable } = new FixedLengthStream(length);
        request.body.pipeTo(writable);
        await env.BUCKET.put(key, readable, { httpMetadata: { contentType: type } });
        return json({ ok: true, key, size: length });
      }

      // تشغيل/تحميل: بيرجّع الملف كستريم، وبيحترم Range عشان التقديم في الأغنية.
      case "/stream": {
        const range = request.headers.get("range");
        const obj = await env.BUCKET.get(key, range ? { range: request.headers } : undefined);
        if (!obj) return new Response("not found", { status: 404 });

        const headers = new Headers();
        obj.writeHttpMetadata(headers);
        headers.set("etag", obj.httpEtag);
        headers.set("accept-ranges", "bytes");

        if (obj.range) {
          const offset = obj.range.offset ?? 0;
          const length = obj.range.length ?? obj.size - offset;
          headers.set("content-range", `bytes ${offset}-${offset + length - 1}/${obj.size}`);
          headers.set("content-length", String(length));
          return new Response(obj.body, { status: 206, headers });
        }
        headers.set("content-length", String(obj.size));
        return new Response(obj.body, { status: 200, headers });
      }

      // قايمة اللي مرفوع فعلًا — التطبيق بيستخدمها لو نزّل نفسه من جديد.
      case "/list": {
        const prefix = url.searchParams.get("prefix") || "songs/";
        const listed = await env.BUCKET.list({ prefix, limit: 1000 });
        return json({
          keys: listed.objects.map((o) => ({ key: o.key, size: o.size, uploaded: o.uploaded })),
        });
      }

      // حذف نسخة من السحابة (مش بيلمس الملف على التليفون).
      case "/delete": {
        if (request.method !== "POST" && request.method !== "DELETE") {
          return json({ error: "method not allowed" }, 405);
        }
        await env.BUCKET.delete(key);
        return json({ ok: true, key });
      }

      default:
        return json({ ok: true, name: "asmaany", usage: ["/health", "/upload", "/stream", "/list", "/delete"] });
    }
  },
};
