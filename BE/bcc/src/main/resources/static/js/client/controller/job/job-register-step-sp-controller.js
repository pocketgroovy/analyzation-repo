(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobRegisterStepSPController',
        ['$scope', 'jobResource', 'draftJobResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window', '$rootScope', 'clientOfferTypeValueResource', 'prefectureValue',
        function($scope, jobResource, draftJobResource, errorHandler, $timeout, bootstrapModal, $window, $rootScope, clientOfferTypeValueResource, prefectureValue) {
        		var ctrl = this;

			// hblab add 01/04/2021
			var offerTypeValue = {};
			clientOfferTypeValueResource.query({}, function (response) {
				for(var i = 0 ; i < response.length ; i++){
					offerTypeValue[response[i].value] = response[i].tagName;
				}
			});
			// end hblab add 01/04/2021
			ctrl.init = function (client, job) {
				ctrl.client = client;
				ctrl.job = job;
				ctrl.offerTypeValues = offerTypeValue;
				ctrl.backUrl = 'client/recruitment/4/' + ctrl.job.jobToken

                // 表示用
        		ctrl.show = angular.copy(ctrl.job);

                // 依頼主で用意するもの
                if (ctrl.job.clientPreparation) {
            		var clientPreparationArr = ctrl.show.clientPreparation.split(',');
            		var textArray = [];
            		var etc = false;
            		for (var i = 0; i < clientPreparationArr.length; i++) {
            			var tmp = (parseInt(clientPreparationArr[i]) == 1) ? true : false;
            			if (tmp) {
            				var text = '';
            				if (i == 0) { text = 'その他'; etc = true; }
            				else if (i == 1) { text = 'なし' }
            				else if (i == 2) { text = '衣装'; }
            				else if (i == 3) { text = 'ヘアメイク'; }
            				else if (i == 4) { text = '昼食'; }
            				else if (i == 5) { text = '宿泊施設'; }
            				else if (i == 6) { text = '機材'; }
            				else if (i == 7) { text = 'PA エンジニア'; }
            				else if (i == 8) { text = 'マイク'; }
            				textArray.push(text);
            			}
            		}
            		ctrl.show.clientPreparation = textArray.join(',');
            		ctrl.show.clientPreparationEtc = etc;
                }
			}

			/**
             * 編集
             */
            //【UIリニューアル】編集
            ctrl.editFirst = function() {
                $timeout(function(){
                    $window.location.pathname = '/client/recruitment/1/' + ctrl.job.jobToken;
                }, 100)

            }
    		
    		$scope.$watch("ctrl.job", function(){
                 //都道府県IDを分割
                 if(ctrl.job.workPrefectureId){
                     ctrl.job.workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                     ctrl.job.workPrefectureCount = 0
                     ctrl.job.workPrefectureIdList = "";
                     for(var j = 1;j <= 47;j++){
                         if(j != 1) ctrl.job.workPrefectureIdList += " ";
                         ctrl.job["workPrefectureId" + j] = ctrl.job.workPrefectureIdArr[j - 1] > 0 ? true : false;
                         ctrl.job.workPrefectureIdArr[j - 1] == 1 ? ctrl.job.workPrefectureCount += 1 : false ;
                         ctrl.job.workPrefectureIdList += ctrl.job["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
                     }
                 }
             });
    		
    		// 表示報酬計算
            ctrl.calcFee = function(fee,ratio){
          	  if (100 == ratio){
          		  return fee;
          	  } else {
          		  return fee * (ratio / 100);
          	  }
            }
            
            ctrl.back = function() {
            	$window.location.href = 'client/cast-offer/4/' + ctrl.job.jobToken;
            }
            
            // TODO 下記は一旦残す　不要であれば削除
            function dateGet(ori){
                // Date型の値を日付・時・分に分解する
                if(ori){
                    var dateData = new Date(ori);
                    return {
                        date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
                        hour:  dateData.getHours(),
                        min: dateData.getMinutes()
                    };
                }
            }

            function dateSet(date,hour,min){
                // 日付・時・分をひとつのDate型の値に纏める
                if(!date) return null;
                return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
            }

            /**
			 * 下書き保存
			 */
    		ctrl.draftSave = function() {

    			// 「編集」の場合はjobIdを指定する
    			var jobId;
    			if (!ctrl.newFlag) jobId = ctrl.job.id;
    				
    			draftJobResource.draft({job: ctrl.job}, function (data) {
    				if (!jobId){
    					$rootScope.$emit("onConversionPage");
    				}

    				bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
    					$window.location.href = '/client/job?tab=0';
    				});
    			}, function (err) {
    				errorHandler.handle(err);
    				console.log(err);
    			});
    		}

		    ctrl.yahoo_snippet_vars = function() {
		        var w = window;
		        w.yahoo_conversion_id = 1000400808;
		        w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
		        w.yahoo_conversion_value = 0;
		        w.yahoo_remarketing_only = false;
		    }
		    ctrl.yahoo_report_conversion = function() {
		    	ctrl.yahoo_snippet_vars();
		        window.yahoo_conversion_format = "3";
		        window.yahoo_is_call = true;
		        var opt = new Object();
		        var conv_handler = window['yahoo_trackConversion'];
		        console.log(typeof(conv_handler));
		        if (typeof(conv_handler) == 'function') {
		        	console.log(typeof(conv_handler));
		            conv_handler(opt);
		        }
		    }

		    //保存
		    ctrl.save = function(){
            	// 「編集」の場合はjobIdを指定する
                var jobId = ctrl.job.id;

                jobResource.edit({job: ctrl.job, id: jobId}, function (data) {
                    if(!jobId){
                        $rootScope.$emit("onConversionPage");
                        $window.google_trackConversion({
                            google_conversion_id : 857868329,
                            google_conversion_label : "wSEcCP7UmW8QqZCImQM",
                            google_remarketing_only : false
                        });
    					ctrl.yahoo_report_conversion();
                    }

                    bootstrapModal.alert('オファーの申請が完了しました。事務局の審査後キャストに公開されます。').result.then(function () {
                      $window.location.href = '/client/recruitment/5/' + ctrl.job.jobToken;
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

        }
    ])
})();