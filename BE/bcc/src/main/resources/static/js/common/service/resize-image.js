//画像圧縮使用例
//画像が複数ある場合
//1.リサイズ処理を配列に格納
//var resizeTask = [];
//if(messageData.img != null){
//  resizeTask.push(resizeImage.resize(messageData.img,messageData.img.name,imageSize));
//}
//if(messageData.img2 != null){
//  resizeTask.push(resizeImage.resize(messageData.img2,messageData.img2.name,imageSize));
//}
//2.$qを使用して非同期処理を同期処理にする
//$q.all(resizeTask).then(function(data){
//
//});
//3.resourceに渡している値にリサイズした画像を格納し、resourceを記述する
//$q.all(resizeTask).then(function(data){
//  for(var i = 0;i < data.length;i++){
//    if(messageData.img1.name == data[i].name){
//      messageData.img1 = data[i];
//    }
//    if(messageData.img2.name == data[i].name){
//      messageData.img2 = data[i];
//    }
//  }
//  messageListResource.edit(messageData, function (data) {
//    bootstrapModal.messageAlert('メッセージが送信されました').result.then(function () {
//        $window.location.reload();
//      });
//    }, function (err) {
//    errorHandler.handle(err);
//      console.log(err);
//  });
//});
//4.resourceのformData.appendする際にファイル名を追加する
//formData.append("file", data[imageName],data[imageName].name);
//
//画像が1つの場合
//1.$qを使用して非同期処理を同期処理にする
//$q.all(resizeImage.resize(messageData.img,messageData.img.name,imageSize)).then(function(data){
//
//});
//2.resourceに渡している値にリサイズした画像を格納し、resourceを記述する
//$q.all(resizeImage.resize(messageData.img,messageData.img.name,imageSize)).then(function(data){
//  messageData.img1 = data[0];
//  messageListResource.edit(messageData, function (data) {
//    bootstrapModal.messageAlert('メッセージが送信されました').result.then(function () {
//        $window.location.reload();
//      });
//    }, function (err) {
//    errorHandler.handle(err);
//      console.log(err);
//  });
//});
//3.resourceのformData.appendする際にファイル名を追加する
//formData.append("file", data[imageName],data[imageName].name);

(function(){
    'use strict';

  var app = angular.module('BijinApp');
  app.service('resizeImage', ['$q','$timeout', function($q,$timeout) {
    
    //画像をbase64に変換
    function convertBase64(baseimage){
        var deferred = $q.defer();
        var reader = new FileReader();
        reader.readAsDataURL(baseimage);
        //fileオブジェクトが連想配列[0]に格納されている場合はこちらを使用する
//        reader.readAsDataURL(baseimage[0]);
        reader.onload = function(e) {  
            deferred.resolve(e.target.result);
        };
        return deferred.promise;
    }

    //画像をリサイズ
    function resizeImage(result,name,minSize){
    	var deferred = $q.defer();
        //MIN_SIZEに合わせてサイズを変更
        var MIN_SIZE = minSize;
        //base64に変換した元画像を格納
        var upMainImg = result;
        //jpg,png等の画像のタイプを取得
        var img_type = upMainImg.substring(5, upMainImg.indexOf(";"));
        
        //img要素を生成
        var image = document.createElement("img");
        image.src = upMainImg;
        
        $timeout(function() {
            //元画像の縦幅と横幅を取得
            var width = image.naturalWidth;
            var height = image.naturalHeight;
        
            //MIN_SIZEからリサイズ後の画像の縦幅と横幅を取得
            var dstWidth, dstHeight;
            dstWidth = width;
            dstHeight = height;
            if (MIN_SIZE != null) {
                if (width > height && height > MIN_SIZE) {
                    dstHeight = MIN_SIZE;
                    dstWidth = width * MIN_SIZE / height;
//            } else {
//              dstHeight = MIN_SIZE;
//              dstWidth = width * MIN_SIZE / height;
//            }
                } else if (height >= width && width > MIN_SIZE) {
                    dstWidth = MIN_SIZE;
                    dstHeight = height * MIN_SIZE / width;
                }
            }

            //画像の向き修正、リサイズ
            var canvas = document.createElement("canvas");
            var context = canvas.getContext("2d");

            canvas.width = dstWidth;
            canvas.height = dstHeight;
            context.drawImage(image, 0, 0, dstWidth, dstHeight);
            var dataURI = canvas.toDataURL(img_type);
  
            var byteString;
            if (dataURI.split(',')[0].indexOf('base64') >= 0) byteString = atob(dataURI.split(',')[1]);
            else byteString = unescape(dataURI.split(',')[1]);

            // separate out the mime component
            var mimeString = dataURI.split(',')[0].split(':')[1].split(';')[0];

            // write the bytes of the string to a typed array
            var ia = new Uint8Array(byteString.length);
            for (var i = 0; i < byteString.length; i++) {
                ia[i] = byteString.charCodeAt(i);
            }
        
            var blob = new Blob([ia], {type:mimeString});
            blob.lastModifiedDate = new Date();
            blob.name = name;
            deferred.resolve(blob);
        }, 100);
        return deferred.promise;
    }
    
    return {
         resize : function(baseimage,name,minSize){
            //minSizeが0の時はそのまま返す
            if(minSize > 0){
                return convertBase64(baseimage).then(function(result){
                    return resizeImage(result,name,minSize);
                });
            }else {
                return baseimage;
            }
         }
    }
  }]);

})();