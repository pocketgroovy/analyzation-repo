(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('clientUploadIdentification',
                {
                   //0 : "今はしない",
                   1 : "顔写真がある画像",
                   2 : "顔写真がない画像"
                });
})();
